package org.zou.util;


import org.zou.result.BizException;

import java.util.Objects;


public class AssertUtil {
    //如果为空的话就抛出异常
    public static void Null(Object obj, int code, String message) {
        if (obj == null) {
            throw new BizException(code, message);
        }
    }

    //如果不为空则爆出异常
    public static void notNull(Object obj, int code, String message) {
        if (obj != null) {
            throw new BizException(code, message);
        }
    }
    //如果为0的话就抛出异常
    public static void Zero(int number, int code, String message) {
        if (number == 0) {
            throw new BizException(code, message);
        }
    }

    //如果不为ture的话就抛出异常
    public static void isTrue(boolean condition, int code, String message) {
        if (condition) {
            throw new BizException(code, message);
        }
    }

    //如果不相等的话就抛出异常
    public static void notEquals(Object a, Object b, int code, String message) {
        if (!Objects.equals(a, b)) {
            throw new BizException(code, message);
        }
    }
// 密码校验
//    public static void checkPassword(String password, String hashedPassword, int code, String message) {
//        if (!PasswordUtil.checkPassword(password, hashedPassword)) {
//            throw new BizException(code, message);
//        }
//    }
}
