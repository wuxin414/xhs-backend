package com.xhs.common.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 日期工具类（线程安全）
 */
public class DateUtil {

    public static final String PATTERN_DATETIME = "yyyy-MM-dd HH:mm:ss";
    public static final String PATTERN_DATE = "yyyy-MM-dd";

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(PATTERN_DATETIME);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(PATTERN_DATE);

    /**
     * 当前时间字符串：yyyy-MM-dd HH:mm:ss
     */
    public static String nowStr() {
        return LocalDateTime.now().format(DATETIME_FORMATTER);
    }

    /**
     * Date → String（yyyy-MM-dd HH:mm:ss）
     */
    public static String formatDateTime(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format(DATETIME_FORMATTER);
    }

    /**
     * String → Date（yyyy-MM-dd HH:mm:ss）
     */
    public static Date parseDateTime(String str) {
        LocalDateTime localDateTime = LocalDateTime.parse(str, DATETIME_FORMATTER);
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取当前时间戳（毫秒）
     */
    public static long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}