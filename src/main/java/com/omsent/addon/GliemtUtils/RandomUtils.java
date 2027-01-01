package com.omsent.addon.GliemtUtils;

import java.security.SecureRandom;
import java.util.concurrent.ThreadLocalRandom;

public final class RandomUtils {
    private RandomUtils() {
        // 私有构造器，防止实例化
    }

    // 字符集：大小写字母 + 数字
    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    // 使用 SecureRandom 生成安全的随机数
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * 生成指定长度的随机字母数字字符串
     * @param length 字符串长度
     * @return 随机字符串
     */
    public static String generateRandomString(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = SECURE_RANDOM.nextInt(ALPHANUMERIC.length());
            sb.append(ALPHANUMERIC.charAt(index));
        }
        return sb.toString();
    }

    /**
     * 生成指定长度的随机字符串（可自定义字符集）
     * @param length 字符串长度
     * @param charset 自定义字符集
     * @return 随机字符串
     */
    public static String generateRandomString(int length, String charset) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        if (charset == null || charset.isEmpty()) {
            throw new IllegalArgumentException("Charset cannot be null or empty");
        }

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = SECURE_RANDOM.nextInt(charset.length());
            sb.append(charset.charAt(index));
        }
        return sb.toString();
    }

    /**
     * 生成指定长度的随机纯字母字符串
     * @param length 字符串长度
     * @return 随机字母字符串
     */
    public static String generateRandomLetters(int length) {
        return generateRandomString(length, "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz");
    }

    /**
     * 生成指定长度的随机纯数字字符串
     * @param length 字符串长度
     * @return 随机数字字符串
     */
    public static String generateRandomNumbers(int length) {
        return generateRandomString(length, "0123456789");
    }

    /**
     * 生成随机长度的随机字符串
     * @param minLength 最小长度
     * @param maxLength 最大长度
     * @return 随机字符串
     */
    public static String generateRandomString(int minLength, int maxLength) {
        if (minLength <= 0 || maxLength < minLength) {
            throw new IllegalArgumentException("Invalid length range");
        }

        int length = SECURE_RANDOM.nextInt(maxLength - minLength + 1) + minLength;
        return generateRandomString(length);
    }

    public static int randomNumberBetween(int min, int max) {
        if (min >= max) {
            int temp = min;
            min = max;
            max = temp;
        }
        if (min == max) {
            return min;
        }
        return ThreadLocalRandom.current().nextInt(min, max);
    }
}
