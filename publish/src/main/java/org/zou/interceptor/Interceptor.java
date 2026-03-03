package org.zou.interceptor;


import com.baomidou.mybatisplus.core.toolkit.Assert;
import io.netty.handler.codec.http.HttpMethod;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.context.support.WebApplicationContextUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.zou.publish.config.TokenException;
import org.zou.util.JwtUtil;
import org.zou.util.JwtUtilTwo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Enumeration;

/**
 * 拦截器
 */
@Component
public class Interceptor implements HandlerInterceptor {

    /**
     * 在请求处理之前进行调用（Controller方法调用之前）
     */
    // 设置白名单list
    private static ArrayList<String> whiteList = new ArrayList<>();

    // 给白名单list添加元素
    static{
        whiteList.add("login");
        whiteList.add("/file/view/");
        whiteList.add("/sms/");
        whiteList.add("/oss/");
        whiteList.add("/alipay/");
        whiteList.add("/blog/my");
        whiteList.add("/blog/get/");
    }



    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)  {
        // 1. 打印访问ip地址
        String requestURI = request.getRequestURI();

        // 防止获取不到header头信息
        if (HttpMethod.OPTIONS.toString().equals(request.getMethod())) {
            return true;
        }
        Enumeration<String> headerNames = request.getHeaderNames();




        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
//            System.out.println(headerName + ": " + request.getHeader(headerName));
        }



        getIp();
        for (String item : whiteList) {
            if (requestURI.contains(item)) {
                return true;
            }
        }


        boolean validate = false;
        String token = request.getHeader("authorization");
        Assert.notNull(token,"token不能为空");
        //token ="eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJaR0lEIjoiMTAwODU1NiIsIm5iZiI6MTcxMDgxODk4NiwiWUhJRCI6IjEwMDg1NTYiLCJZSEdIIjoiYWRtaW45IiwiZXhwIjoxNzEwOTA1Mzg2LCJpYXQiOjE3MTA4MTg5ODYsIllIWE0iOiLnrqHnkIblkZgifQ._0RqoUwEfd3nNTK-LX-BUuq_zWcYbrQb_-sqPbfY_ZE";
        try {
            String[] s = token.split(" ");
            ApplicationContext context = WebApplicationContextUtils.getRequiredWebApplicationContext(request.getServletContext());
            JwtUtil jwtUtilTwo = context.getBean(JwtUtil.class);
            validate = jwtUtilTwo.validate(s[1]);
            Assert.isTrue(validate,"token验证失败");
        } catch (TokenException e) {
            e.printStackTrace();
        }

        return validate;
    }

    //ip获取公共方法
    public void getIp() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        System.out.println("["+ LocalDateTime.now() +"]" + request.getRemoteAddr() +request.getRequestURI());


    }

}
