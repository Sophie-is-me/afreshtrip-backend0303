package org.zou.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderNoUtil {

    // 时间格式化对象（线程安全用 ThreadLocal 包裹）
    private static final ThreadLocal<SimpleDateFormat> DATE_FORMAT =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyyMMddHHmmss"));

    private static final Random RANDOM = new Random();
    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private static final int MAX_COUNTER = 9999;

    /**
     * 生成通用订单号
     * @param prefix 订单前缀（例如 "ORD", "PAY", "REF"）
     * @return 订单号字符串
     */
    public static String generate(String prefix) {
        // 时间部分
        String timePart = DATE_FORMAT.get().format(new Date());

        // 自增序列部分（防止同一毫秒重复）
        int count = COUNTER.updateAndGet(i -> (i >= MAX_COUNTER ? 0 : i + 1));
        String counterPart = String.format("%04d", count);

        // 随机部分
        int randomPart = RANDOM.nextInt(9000) + 1000; // 4位随机数

        // 拼接
        return prefix + timePart + counterPart + randomPart;
    }

    /**
     * 默认订单号（无前缀）
     */
    public static String generate() {
        return generate("");
    }

    public static void main(String[] args) {
        // 示例
        System.out.println(OrderNoUtil.generate("ORD"));
        System.out.println(OrderNoUtil.generate("PAY"));
        System.out.println(OrderNoUtil.generate());
    }
}
