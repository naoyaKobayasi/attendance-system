package com.example.attendance.service;

import java.security.SecureRandom;

/** 仮パスワード生成(英字+数字を必ず含む12文字、紛らわしい文字は除外)。 */
public final class PasswordGenerator {
    private static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final SecureRandom RND = new SecureRandom();

    private PasswordGenerator() {
    }

    public static String generate() {
        return generate(12);
    }

    public static String generate(int length) {
        String all = LETTERS + DIGITS;
        char[] c = new char[length];
        c[0] = LETTERS.charAt(RND.nextInt(LETTERS.length()));
        c[1] = DIGITS.charAt(RND.nextInt(DIGITS.length()));
        for (int i = 2; i < length; i++) {
            c[i] = all.charAt(RND.nextInt(all.length()));
        }
        for (int i = length - 1; i > 0; i--) { // シャッフル
            int j = RND.nextInt(i + 1);
            char t = c[i]; c[i] = c[j]; c[j] = t;
        }
        return new String(c);
    }
}
