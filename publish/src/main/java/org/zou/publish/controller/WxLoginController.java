package org.zou.publish.controller;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.zou.dto.UserDto;
import org.zou.dto.WxDto;
import org.zou.publish.domain.AjaxResult;
import org.zou.publish.model.WxUser;
import org.zou.publish.service.IWxUserService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/wx")
public class WxLoginController {

    @Autowired
    private IWxUserService wxUserService;

    /**
     * 登录分为用户小程序登录和后台员工登录
     **/


    /**
     * 小程序端微信用户登录
     */

    private static final String APPID = "wxe5346f9f3511266a"; // 你的小程序AppID

    private static final String SECRET = "9024ecd57b94a716ddd927f67e42537b"; // 你的小程序AppSecret


    @PostMapping("/user/login")
    public AjaxResult login(@RequestBody WxDto wxDto) throws IOException {
        // 构造请求微信服务器的URL
        String code = wxDto.getCode();
        Map<String, String> params = new LinkedHashMap<>();
        params.put("appid", APPID);
        params.put("secret", SECRET);
        params.put("js_code", code);

        String requestUrl = "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";
        requestUrl = String.format(requestUrl, APPID, SECRET, code);

        // 使用RestTemplate发起请求
        RestTemplate restTemplate = new RestTemplate();

        // 发起GET请求
        ResponseEntity<String> response = restTemplate.getForEntity(requestUrl, String.class, params);

        if (response.getStatusCode().is2xxSuccessful()) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(response.getBody());

                // 获取session_key和openid
                String sessionKey = jsonNode.get("session_key").asText();
                String openid = jsonNode.get("openid").asText();
//                WxUserData wxUserData = new WxUserData();
//                wxUserData.setUserOpenId(openid);
//                wxUserData.setUserSession(sessionKey);
//                wxUserData.setUserNickName(nickName);
//                wxUserData.setUserAvatarUrl(avatarUrl);
//                wxUserDataService.wxUserLogin(wxUserData);

                //生成JWT
//                JwtDto jwtDto = new JwtDto();
//                if (wxUserData != null){
//                    Map<String, Object> claims = new HashMap<>();
//                    claims.put("openid", openid);
//                    claims.put("session_key", sessionKey);
//                    claims.put("nickName", nickName);
//                    claims.put("avatarUrl", avatarUrl);
//                    String jwt = JwtUtils.generateJwt(claims);
//                    jwtDto.setJwt(jwt);
//                }
                // 返回session_key和openid
                WxUser wxUser = new WxUser();
                wxUser.setWxId(openid);
                wxUser.setAvatar(wxDto.getAvatarUrl());
                wxUser.setWxName(wxDto.getNickName());
                wxUser.setPhone(wxDto.getPhone());
                wxUser.setSex(wxDto.getSex());
                wxUser.setLoginDate(LocalDateTime.now());
                RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
                HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
                wxUser.setLoginIp(request.getRemoteAddr());
                UserDto user = wxUserService.getUserByOpenId(wxUser);
                return  AjaxResult.success(user,"登录成功");

            } catch (IOException e) {
                return AjaxResult.error("错误");
            }
        } else {
            ResponseEntity<String> body = ResponseEntity.status(response.getStatusCode()).body(response.getBody());
            return AjaxResult.success(body,"登陆失败");
        }
    }
}
