package org.zou.config;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
@Data
public class AlipayConfig2 {

        @Value("${alipay.appId}")
        private String appId;

        @Value("${alipay.privateKey}")
        private String privateKey;

        @Value("${alipay.alipayPublicKey}")
        private String alipayPublicKey;

        @Value("${alipay.gatewayUrl}")
        private String gatewayUrl;

        @PostConstruct
        public void init(){
                System.out.println(this.appId);
                System.out.println(this.privateKey);
                System.out.println(this.alipayPublicKey);
                System.out.println(this.gatewayUrl);
        }

        /**
         * 初始化支付宝客户端
         */
        @Bean
        public AlipayClient alipayClient() {
            return new DefaultAlipayClient(
                    gatewayUrl,
                    appId,
                    privateKey,
                    "json",
                    "UTF-8",
                    alipayPublicKey,
                    "RSA2"  // 签名方式，推荐RSA2
            );
        }
}
