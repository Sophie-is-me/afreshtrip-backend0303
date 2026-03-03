package org.zou.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zou.allenum.RoleTypeEnum;
import org.zou.util.CodeGenerator;
import org.zou.util.JwtUtil;
import org.zou.web.mapper.ClientVerifMapper;
import org.zou.web.mapper.UsersMapper;
import org.zou.web.model.ClientVerif;
import org.zou.web.model.Subscriptions;
import org.zou.web.model.Users;
import org.zou.web.service.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
//@ConditionalOnProperty(name = "aliyun.sms.endpoint")
public class SmsServiceImpl implements SmsService {

    private final ComSmsService comSmsService;

    private final UsersMapper usersMapper;

    private final UserSyncService userSyncService ;

    private final JwtUtil jwtUtil;

    private final ISubscriptionsService iSubscriptionsService;

    private  final ClientVerifMapper clientVerifMapper;

    @Override
    @Transactional
    public boolean sendSms(String phone) {
        String code = CodeGenerator.generateCode();
        log.debug("Generated SMS code for phone {}: {}", phone, code);
//        boolean sent = true;
        // 调用短信服务
        boolean sent = comSmsService.send(phone, code);
        if (sent) {
            // 存储验证码到数据库，过期时间5分钟
//            LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);

//            usersMapper.update(null,
//                new LambdaUpdateWrapper<Users>()
//                    .set(Users::getSmsCode, code)
//                    .set(Users::getSmsCodeExpiry, expiry)
//                    .eq(Users::getPhone, phone)
//                    .eq(Users::getIsDeleted, false)
//            );

            // 新增短信服务数据
            OffsetDateTime now =  OffsetDateTime.now();
            // 五分钟后过期
            OffsetDateTime  fiveMinutesLater = now.plusMinutes(5);


            // 如果没有找到用户记录，创建一个临时记录用于存储验证码
            Users tempUser = usersMapper.selectOne(
                new LambdaQueryWrapper<Users>()
                    .eq(Users::getPhone, phone)
                    .eq(Users::getIsDeleted, false)
            );

            if (tempUser == null) {
                // 创建临时用户记录
                tempUser = new Users();
                tempUser.setPhone(phone);
                tempUser.setEmail(phone+"@temp.com"); // Set empty email for SMS temp user
                tempUser.setNickname(phone); // Set nickname to phone for temp user
                tempUser.setRole(RoleTypeEnum.ROLE_USER.getCode());
                tempUser.setIsActive(true);
//                tempUser.setSmsCode(code);
//                tempUser.setSmsCodeExpiry(expiry);
                tempUser.setIsDeleted(false);
                tempUser.setCreatedAt(now);
//                tempUser.setUpdatedAt(LocalDateTime.now());

                usersMapper.insert(tempUser);
                log.info("Created temporary user record for phone: {}", phone);
            }

            ClientVerif clientVerif = new ClientVerif();
            clientVerif.setIsUsed(false);
            clientVerif.setVeriCode(code);
            // 开始时间
            clientVerif.setCreatedAt(now);
            // 过期时间
            clientVerif.setExpiresAt(fiveMinutesLater);
            clientVerif.setIsUsed(false);
            clientVerif.setPassword("");
            clientVerif.setClientId(tempUser.getId());
            clientVerifMapper.insert(clientVerif);

            log.info("SMS code sent and stored for phone: {}", phone);
        } else {
            log.warn("Failed to send SMS to phone: {}", phone);
        }
        return sent;
    }

    /**
     * 校验短信码
     * @param phone
     * @param code
     * @return
     */
    @Override
    @Transactional
    public Map<String, Object> checkSms(String phone, String code) {
        log.debug("Verifying SMS code for phone: {}", phone);

        // 获取用户信息
        Users user = usersMapper.selectOne(
                new LambdaQueryWrapper<Users>()
                        .eq(Users::getPhone, phone)
                        .eq(Users::getIsDeleted, false)
        );
        if (user == null  ) {
            log.warn("No SMS code found for phone: {}", phone);
            return Map.of("success", false, "message", "未找到用户");
        }

        Long userId = user.getId();
        // 获取验证码信息
        LambdaQueryWrapper<ClientVerif> queryWrapper = new LambdaQueryWrapper<ClientVerif>()
                .eq(ClientVerif::getClientId, userId) // 匹配client_id=1（这里用数据库字段名或实体类驼峰名均可）
                .orderByDesc(ClientVerif::getId) // 按id降序排序，最大的id排在第一位
                .last("LIMIT 1"); // 只取第一条（PostgreSQL/Mysql通用，Oracle需改ROWNUM=1）
        ClientVerif clientVerif = clientVerifMapper.selectOne(queryWrapper);

        // 验证码
        String veriCode = "";

        if (clientVerif == null || clientVerif.getVeriCode() == null) {
            log.warn("No SMS code found for phone: {}", phone);
            return Map.of("success", false, "message", "未找到验证码");
        }
        veriCode = clientVerif.getVeriCode();

        // 检查过期
        if (clientVerif.getExpiresAt() != null && clientVerif.getExpiresAt().isBefore(OffsetDateTime.now())) {
            log.warn("SMS code expired for phone: {}", phone);
            return Map.of("success", false, "message", "验证码已过期");
        }

        // 比较验证码（不区分大小写）
        if (!veriCode.equalsIgnoreCase(code)) {
            log.warn("Invalid SMS code for phone: {}", phone);
            return Map.of("success", false, "message", "验证码错误");
        }


//        usersMapper.update(null,
//            new LambdaUpdateWrapper<Users>()
//                .set(Users::getSmsCode, null)
//                .set(Users::getSmsCodeExpiry, null)
//                .eq(Users::getPhone, phone)
//        );
        // 验证成功，清除验证码
        clientVerif.setIsUsed(true);
        clientVerifMapper.updateById(clientVerif);

        // 查找或创建用户
//        Users securityUser = userSyncService.findOrCreateUserByPhone(phone);
        // 查询订阅表获取订阅vip等级字段 如果空为 0


        // 生成JWT token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("phone", user.getPhone());
        claims.put("role", user.getRole());
        claims.put("type", "sms"); // 标识这是SMS登录的token

        String token = jwtUtil.generateToken(claims);

        // 更新最后登录时间
        usersMapper.update(null,
            new LambdaUpdateWrapper<Users>()
                .set(Users::getLastLoginAt, LocalDateTime.now())
                .eq(Users::getId, user.getId())
        );

        log.info("SMS login successful for phone: {}, userId: {}", phone, user.getId());
        // 查询订阅用户等级  周/月/年/季
        Subscriptions subscriptions = iSubscriptionsService.getSubscripByUserId(user.getId());
        Long payType = 0L;
        if(subscriptions != null){
            payType = subscriptions.getLevelId();
        }
        return Map.of(
            "success", true,
            "message", "登录成功",
            "token", token,
            "userId", user.getId(),
            "nickname", user.getNickname(),
            "phone", user.getPhone(),
                "payType",payType
        );
    }
}
