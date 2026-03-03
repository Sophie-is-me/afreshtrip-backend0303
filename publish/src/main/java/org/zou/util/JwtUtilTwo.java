package org.zou.util;


import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.json.JSONObject;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.zou.dto.UserDto;

import java.util.HashMap;
import java.util.Map;


@Component
@Data
public class JwtUtilTwo {
    @Value("${jwt.secret}")
    private String secretKey;

    /**
     * 校验token
     * @param token
     * @return
     */
    public boolean validate(String token)  {
        JWT jwt = JWTUtil.parseToken(token).setKey(secretKey.getBytes());
        boolean validate = jwt.validate(0);
        System.out.println("JWT token校验结果：validate =" + validate   );
        return validate;
    }


    /**
     * 创建token
     * @return
     */
    public  String createToken(UserDto user) {
        DateTime now = DateTime.now();
        DateTime expTime = now.offsetNew(DateField.HOUR, 24);
        Map<String, Object> payload = new HashMap<>();
        // 签发时间
        payload.put(JWTPayload.ISSUED_AT, now);
        // 过期时间
        payload.put(JWTPayload.EXPIRES_AT, expTime);
        // 生效时间
        payload.put(JWTPayload.NOT_BEFORE, now);
        // 内容
        payload.put("id", user.getId());
        payload.put("wxName",user.getWxName());
        payload.put("wxId",user.getWxId());
        payload.put("sex",user.getSex());
        payload.put("phone",user.getPhone());
        // 生成 Token
        String token = JWT.create()
                .setPayload("payload",payload) // 设置 payload 数据
                .setKey(secretKey.getBytes()) // 设置密钥
//                    .setIssuer(issuer)
//                    .setAlgorithm("HS256") // 设置 HMAC SHA256 算法
                .sign()
                ; // 签名生成 Token
        return token;
    }



    /**
     * 获取用户信息
     * @param request
     */
    public  UserDto getUser(HttpServletRequest request ) {
        String token = getToken(request);
        JSONObject jsonObject = getJSONObject(token);
        String id = jsonObject.getStr("id");
        String wxName = jsonObject.getStr("wxName");
        String wxId = jsonObject.getStr("wxId");
        String sex = jsonObject.getStr("sex");
        String phone = jsonObject.getStr("phone");
        UserDto user = new UserDto();
        user.setId(Long.valueOf(id));
        user.setWxName(wxName);
        user.setWxId(wxId);
        user.setSex(sex);
        user.setPhone(phone);
        return  user ;
    }

    public static String getToken(HttpServletRequest request) {
        String token = request.getHeader("authorization");
        Assert.notNull(token,"用户未登录");
        String[] s = token.split(" ");
        return s[1];
    }


    public static JSONObject getJSONObject(String token) {
        JWT jwt = JWTUtil.parseToken(token).setKey(token.getBytes());
        JSONObject payloads = jwt.getPayloads();
        payloads.remove(JWTPayload.ISSUED_AT);
        payloads.remove(JWTPayload.EXPIRES_AT);
        payloads.remove(JWTPayload.NOT_BEFORE);
        return payloads.getJSONObject("payload");
    }


}
