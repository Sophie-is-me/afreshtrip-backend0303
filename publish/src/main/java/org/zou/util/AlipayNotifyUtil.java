package org.zou.util;
import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * 支付宝回调验签工具类
 */
@Component
public class AlipayNotifyUtil {

    @Value("${alipay.alipayPublicKey}")
    private String alipayPublicKey; // 支付宝公钥

    @Value("${alipay.charset}")
    private String charset; // 编码格式

    @Value("${alipay.signType}")
    private String signType; // 签名类型

    /**
     * 验证支付宝回调签名
     * @param request 支付宝回调的request
     * @return true=验签成功，false=验签失败
     */
    public boolean verifyNotifySign(HttpServletRequest request) {
        try {
            // 1. 从request中获取所有回调参数（支付宝传过来的key-value）
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (Iterator<String> iter = requestParams.keySet().iterator(); iter.hasNext(); ) {
                String name = iter.next();
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                // 去除参数值中的空格（支付宝要求）
                params.put(name, valueStr.trim());
            }

            // 2. 核心：调用支付宝SDK的验签方法
            // 参数说明：参数map + 支付宝公钥 + 编码 + 签名类型
            return AlipaySignature.rsaCheckV1(
                    params,
                    alipayPublicKey,
                    charset,
                    signType
            );
        } catch (AlipayApiException e) {
            // 验签异常=验签失败
            e.printStackTrace();
            return false;
        }
    }
}