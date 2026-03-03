package org.zou.result;
import lombok.Getter;

/**
 * 自定义业务异常
 */
public class BizException extends RuntimeException {
    @Getter
    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}