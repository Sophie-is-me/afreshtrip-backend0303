package org.zou;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAspectJAutoProxy
@MapperScan({"org.zou.publish.mapper","org.zou.web.mapper"})
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class);
    }
}
