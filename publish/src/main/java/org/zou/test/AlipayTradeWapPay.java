package org.zou.test;



import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.CertAlipayRequest;
import com.alipay.api.AlipayConfig;
import com.alipay.api.response.AlipayTradeWapPayResponse;
import com.alipay.api.domain.AlipayTradeWapPayModel;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.alipay.api.FileItem;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;

/**
 * 测试类
 */
public class AlipayTradeWapPay {

    public static void main(String[] args) throws AlipayApiException {
        String privateKey = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCtPaFkgl/ONBTzCcEuJkrV/EHD4winw+/cvzFxb8nrnPOpK1TSDS8fCHa3qLhAu5iphHuOrVZwkyn2vYPyGN1KxfsH0alw/COrhS9PAB3uqS43yjoMy+9bdBES7C3aXM9vcwt0ZPRl1CXumh7hsFruQIqDsDL1+g8Lh3bxjspOUMVp4F2Wv/iw/L9iGYJ7+/YFQ+WQKsd3zT+Txh9XRZZNhwKAt/plR847a7S5Gr0GlKzacWnft8zmzhELriF1XzLEJ71HmwdknZhyxO1w095S+xWNoGRF9j/NrabqTSaTfZGF/W+BsROi7jg/wewAz5rWBejNs+VKdDHbAuJIrYLjAgMBAAECggEAMNY96CKktXGTMkxerA7Za+d39qvK5dhjhvxTCOJ1rrkJK3huqeRTk1EEfpPOlVkNGUSivD77LjMeUlNsndQKliinsrWVKae6uoCKLKAg0AXbZJjasn7PFB3tLkNsTbF6PLXW1dIb35TluJSz/fWEPMPvCF6kjxkWIq7mhgQ13cuKhVKg8Vx/PSmhzYytRcQCyCf+1OOxTUyOWgvT+6TdwE1GTnLfOC56bAn+Tg+uPA88dx0gcScbVxX1/6w/Am4zzCyoe0ds4W9db3TMm16eGqC/1U1bCOlhm6PDJQ7xwH8XvqFDHORc0V7LMAXUYmza0NXtelhOwtavn5DQyFbVgQKBgQDYBrvG62D/gHHMvWucZ0QejtF3VHRzH9uY0q3+b0KdyCQblS6rFYHaxyk3PFDgND5PHyqNWbwIYHA8hTU80eQe3PcvJT5OjmZxZB1SfZCxPqw3f4uv+wIE3g7bNzRDqGFuiV6JYJUWJLCCXWG/ONRrG9AOT412Ai5o9v7x1JMcQQKBgQDNTCAGrBJTDdyQPsyX8AkvmhpfT7Mx+rgN8xmf6LTepgSntdNrV7sph3WL/pjVfr+AoaJLDaU9jyzVCwVOWtPvzTA9xFxN2ilBmFSMVEhvXaAL7vFLy/d6tCECQWAK3+bwH4oFSmUyzZNEXCkoonDBi1ZQqGNOG5CsTRVoVp8mIwKBgQCKfsakIQNuysoqmMYE36+sZ6Oi/WIq7KG8uFUUagArZ8S+akYhKQi3WjfyUZkIJHZOA40kUgNa23kZU81t0KKPptpSP25Srri+uZCS8i1xdNy0N/E2QZZpyHN910aKmcjdNPSG3oS2TY9cBMJF9gk5IfuhMR9gKMXYRYHtSHuIAQKBgQCbyM9ooLxK//LGFpFkHkaqM5MdjjoZi/qMw1NHj+toJKzVotkq1Gj3C458TBcnssWY0452y4T/YJ0RkQpWuf+nMZoQ1OeCQDEcUH6f+fj5YR9ozsmVzdIe73842ekKd3sj7ZrrhteiJHNC5XhqGFHd3GEEVbL9e1deGCRNh6W+5wKBgDkTshyg1Zq3J0Phb5xO1HIqrrCwHpTLaIImQTetz0Jc17pvMlao4CNJ0hgCD5qEqIggTp2gBq+IBOGkAeuKPEn4DeIMz4ZteSa3mNy0+bu38L1cEAptG/2AaVFjbEYMwyqhgPfUL6Axvo0S9ebuCDjmsrKaQbKhEm3XBEWi7Bq6";
        String alipayPublicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAugpWyYrrIa/3sXw/1OksLzRPvp1RyEgulJibUjcOB02t075O6UhC3fAkMloqpfzQO2S2jbD5PO1tRl34H3PDMut9ZiXIzwbmOCuSN8s/vXK9kV9gpkqwvBaeCqTBJobemeqzruGJ90HfTvAQie9aBPdghcBndit09fXH2I2wFhd1q0nPmcrZyKzchK6ge9uVKFKftlqi0yH7ZyMEi5QOmHYN4ayNOfFXLVCxoKhG+AgZ8NHXwWgTdbMMRm981rnfFH7Zst55U83ZbJ5WgPf4+C+uPgBXEcKO3zUt7hqfJM8+9dtIpBnkvm9DxsM+jotUHpd8Zv1FiqawUXC7jSLbgQIDAQAB";
        AlipayConfig alipayConfig = new AlipayConfig();
        alipayConfig.setServerUrl("https://openapi-sandbox.dl.alipaydev.com/gateway.do");
        alipayConfig.setAppId("9021000161640737");
        alipayConfig.setPrivateKey(privateKey);
        alipayConfig.setFormat("json");
        alipayConfig.setAlipayPublicKey(alipayPublicKey);
        alipayConfig.setCharset("UTF-8");
        alipayConfig.setSignType("RSA2");
        AlipayClient alipayClient = new DefaultAlipayClient(alipayConfig);
        AlipayTradeWapPayRequest request = new AlipayTradeWapPayRequest();
        AlipayTradeWapPayModel model = new AlipayTradeWapPayModel();
        model.setOutTradeNo("70501111111S001111119");
        model.setTotalAmount("9.00");
        model.setSubject("大乐透");
        model.setProductCode("QUICK_WAP_WAY");
        model.setSellerId("2088102147948060");
        request.setBizModel(model);
        AlipayTradeWapPayResponse response = alipayClient.pageExecute(request, "POST");
        // 如果需要返回GET请求，请使用
        // AlipayTradeWapPayResponse response = alipayClient.pageExecute(request, "GET");
        String pageRedirectionData = response.getBody();
        System.out.println(pageRedirectionData);
        if (response.isSuccess()) {
            System.out.println("调用成功");
        } else {
            System.out.println("调用失败");
            // sdk版本是"4.38.0.ALL"及以上,可以参考下面的示例获取诊断链接
            // String diagnosisUrl = DiagnosisUtils.getDiagnosisUrl(response);
            // System.out.println(diagnosisUrl);
        }
    }
}