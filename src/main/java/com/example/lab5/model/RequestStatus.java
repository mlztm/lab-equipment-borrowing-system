package com.example.lab5.model;

/**
 * 借用申请状态机：PENDING -> APPROVED -> BORROWED -> RETURNED
 *                          \-> REJECTED
 * 状态迁移只允许通过 BorrowRequest 上的业务方法完成，外部不能直接 set。
 */
public enum RequestStatus {
    PENDING("待审批"),
    APPROVED("已批准"),
    REJECTED("已驳回"),
    BORROWED("借用中"),
    RETURNED("已归还");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String getTagClass() {
        switch (this) {
            case PENDING:
                return "warn";
            case APPROVED:
                return "info";
            case BORROWED:
                return "borrowed";
            case RETURNED:
                return "ok";
            default:
                return "off";
        }
    }
}
