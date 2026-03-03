package org.zou.util;


import cn.hutool.json.JSONObject;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.zou.dto.UserDto;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
@Slf4j
@Component
public class JwtUtil {

    @Value("${secretKey}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    private SecretKey getSigningKey() {
        // 将字符串转换为符合 HS256 的 SecretKey
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    //获取token剩余时间
    public long getRemainingTime(String token) {
        Claims claims = parseToken(token);
        Date expiration = claims.getExpiration();
        long diff = expiration.getTime() - System.currentTimeMillis();
        return diff > 0 ? diff / 1000 : 0;
    }

    /**
     * 校验token
     * @param token
     * @return
     */
    public boolean validate(String token)  {
        JWT jwt = JWTUtil.parseToken(token).setKey(secret.getBytes());
        boolean validate = jwt.validate(0);
        System.out.println("JWT token校验结果：validate =" + validate   );
        return validate;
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
        return payloads;
    }

    /**
     * 获取用户信息
     * @param request
     */
    public UserDto getUser(HttpServletRequest request ) {
        String token = getToken(request);
        JSONObject jsonObject = getJSONObject(token);
        String id = jsonObject.getStr("userId");
        String wxName = jsonObject.getStr("role");
        String wxId = jsonObject.getStr("type");
        String phone = jsonObject.getStr("phone");
        UserDto user = new UserDto();
        user.setId(Long.valueOf(id));
//        user.setWxName(wxName);
//        user.setWxId(wxId);
//        user.setSex(sex);
        user.setPhone(phone);
        return  user ;
    }

    /**
     * 可登录可游客状态时用这个方法获取用户ID
     */
    public Long getLoginUserId(HttpServletRequest request){
        Long userId = 0L;
        String token = request.getHeader("authorization");
        if(StringUtils.isNotBlank(token)){
            UserDto user = getUser(request);
            userId = user.getId();
            log.info("=========登录状态：已登录,登录人员ID: {}",userId);
        }else {
            log.info("=========登录状态：游客登录");
        }
        return userId;
    }
}

