package com.coffee.common;

public class UserContext {
    private static final ThreadLocal<Long> userIdHolder = new ThreadLocal<>();
    private static final ThreadLocal<String> phoneHolder = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        userIdHolder.set(userId);
    }

    public static Long getUserId() {
        return userIdHolder.get();
    }

    public static void setPhone(String phone) {
        phoneHolder.set(phone);
    }

    public static String getPhone() {
        return phoneHolder.get();
    }

    public static void clear() {
        userIdHolder.remove();
        phoneHolder.remove();
    }
}
