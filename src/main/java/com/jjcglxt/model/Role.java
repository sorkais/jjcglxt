package com.jjcglxt.model;

public enum Role {
    管理员, 用户;

    public static Role fromString(String s) {
        if (s == null) return 用户;
        return "管理员".equals(s) ? 管理员 : 用户;
    }

    public String toString() {
        return this == 管理员 ? "管理员" : "用户";
    }
}

