package com.example.lab5.model;

import java.sql.Timestamp;

public class Equipment {
    private Long id;
    private String name;
    private String category;
    private String labRoom;
    private int totalQuantity;
    private int availableQuantity;
    private EquipmentStatus status;
    private int version;
    private Timestamp createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLabRoom() {
        return labRoom;
    }

    public void setLabRoom(String labRoom) {
        this.labRoom = labRoom;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    /**
     * 业务规则：库存变动后由数量派生状态，维修状态除外（维修由人工置位）。
     */
    public void refreshStatus() {
        if (status == EquipmentStatus.UNDER_REPAIR) {
            return;
        }
        if (availableQuantity <= 0) {
            status = EquipmentStatus.OUT_OF_STOCK;
        } else if (availableQuantity <= totalQuantity / 3) {
            status = EquipmentStatus.LOW_STOCK;
        } else {
            status = EquipmentStatus.AVAILABLE;
        }
    }

    public boolean canBorrow(int quantity) {
        return status != null && status.isBorrowable() && quantity <= availableQuantity;
    }
}
