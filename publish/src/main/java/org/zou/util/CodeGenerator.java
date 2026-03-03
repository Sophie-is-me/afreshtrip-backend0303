package org.zou.util;

import java.security.SecureRandom;

public class CodeGenerator {
    private static final SecureRandom random = new SecureRandom();

    // 生成6位数的验证码
    public static String generateCode() {
        return String.format("%06d", random.nextInt(1000000));
    }

}
