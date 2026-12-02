package com.example.lab5.model;

public enum UserRole {
    ADMIN("管理员"),
    TEACHER("教师"),
    STUDENT("学生");

    private final String label;

    UserRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** 审批、借出、归还的权限：管理员与教师。学生只能申请和查看自己的申请。 */
    public boolean canApprove() {
        return this == ADMIN || this == TEACHER;
    }
}
