package com.coffee.common;

public class EmployeeContext {
    private static final ThreadLocal<Long> EMPLOYEE_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> EMPLOYEE_NAME = new ThreadLocal<>();
    private static final ThreadLocal<Long> ROLE_ID = new ThreadLocal<>();

    public static void setEmployeeId(Long id) {
        EMPLOYEE_ID.set(id);
    }

    public static Long getEmployeeId() {
        return EMPLOYEE_ID.get();
    }

    public static void setEmployeeName(String name) {
        EMPLOYEE_NAME.set(name);
    }

    public static String getEmployeeName() {
        return EMPLOYEE_NAME.get();
    }

    public static void setRoleId(Long id) {
        ROLE_ID.set(id);
    }

    public static Long getRoleId() {
        return ROLE_ID.get();
    }

    public static Long getCurrentId() {
        return EMPLOYEE_ID.get();
    }

    public static void clear() {
        EMPLOYEE_ID.remove();
        EMPLOYEE_NAME.remove();
        ROLE_ID.remove();
    }
}
