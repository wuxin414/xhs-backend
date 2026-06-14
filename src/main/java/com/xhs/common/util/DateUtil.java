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
     * 把数据库查出来的 Date 变成好看的字符串。
     */
    public static String formatDateTime(Date date) {
        return date.toInstant()  //把 Date 转成 时间戳对象
                .atZone(ZoneId.systemDefault())  // 加上系统时区
                .toLocalDateTime()  // 转成 Java8 新时间
                .format(DATETIME_FORMATTER);  // 格式化成字符串
    }

    /**
     * String → Date（yyyy-MM-dd HH:mm:ss）
     * 把字符串转成日期，存数据库用。
     */
    public static Date parseDateTime(String str) {
        LocalDateTime localDateTime = LocalDateTime.parse(str, DATETIME_FORMATTER);
        // 加上时区 → 转成时间戳 → 最后转成 Date 返回
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取当前时间戳（毫秒）
     */
    public static long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}