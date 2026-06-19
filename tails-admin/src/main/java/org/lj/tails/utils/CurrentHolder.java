package org.lj.tails.utils;

public class CurrentHolder {
    private static final ThreadLocal<Integer> ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> NAME_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE_TYPE_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Integer> CLAZZ_ID_HOLDER = new ThreadLocal<>();

    public static void setCurrentId(Integer employeeId) {
        ID_HOLDER.set(employeeId);
    }

    public static Integer getCurrentId() {
        return ID_HOLDER.get();
    }

    public static void setCurrentName(String name) {
        NAME_HOLDER.set(name);
    }

    public static String getCurrentName() {
        return NAME_HOLDER.get();
    }

    public static void setCurrentRole(String role) {
        ROLE_HOLDER.set(role);
    }

    public static String getCurrentRole() {
        return ROLE_HOLDER.get();
    }

    public static void setCurrentRoleType(String roleType) {
        ROLE_TYPE_HOLDER.set(roleType);
    }

    public static String getCurrentRoleType() {
        return ROLE_TYPE_HOLDER.get();
    }

    public static void setCurrentClazzId(Integer clazzId) {
        CLAZZ_ID_HOLDER.set(clazzId);
    }

    public static Integer getCurrentClazzId() {
        return CLAZZ_ID_HOLDER.get();
    }

    public static void remove() {
        ID_HOLDER.remove();
        NAME_HOLDER.remove();
        ROLE_HOLDER.remove();
        ROLE_TYPE_HOLDER.remove();
        CLAZZ_ID_HOLDER.remove();
    }
}
