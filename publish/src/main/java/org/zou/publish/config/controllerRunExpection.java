package org.zou.publish.config;

import com.baomidou.mybatisplus.core.exceptions.MybatisPlusException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.zou.publish.domain.AjaxResult;

@RestControllerAdvice
public class controllerRunExpection {

    @ExceptionHandler(RuntimeException.class)
    public AjaxResult handleException(Exception e){
        if (e instanceof MybatisPlusException) {
            System.out.println("输出异常" + e.getMessage());
            if("token验证失败".equals(e.getMessage())){
               return AjaxResult.error(886,e.getMessage());
            }
            return AjaxResult.error(  e.getMessage());
        }
        else if(e instanceof  TokenException){
            return AjaxResult.error(403,e.getMessage());
        }
        else{
            e.printStackTrace();
            System.out.println(e.getMessage());
            return AjaxResult.error(e.getMessage());
        }
    }


}
