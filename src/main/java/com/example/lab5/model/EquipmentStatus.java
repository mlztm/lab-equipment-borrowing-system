package com.example.lab5.model;

/**
 * 设备状态。派生状态由库存数量计算，不作为人工输入。
 */
public enum EquipmentStatus {
    AVAILABLE("可借用"),
    LOW_STOCK("库存紧张"),
    OUT_OF_STOCK("已借完"),
    UNDER_REPAIR("维修中");

    private final String label;

    EquipmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** 只有可借用的设备才能提交申请。 */
    public boolean isBorrowable() {
        return this == AVAILABLE || this == LOW_STOCK;
    }

    /** 页面标签样式：ok 绿 / warn 橙 / off 灰。 */
    public String getTagClass() {
        switch (this) {
            case AVAILABLE:
                return "ok";
            case LOW_STOCK:
                return "warn";
            default:
                return "off";
        }
    }
}
