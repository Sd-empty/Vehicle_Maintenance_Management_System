package com.vehicle.maintenance.entity.enums;

/**
 * 维修进度状态枚举
 */
public enum ProgressStatus {
    NOT_STARTED("未开始"),
    IN_PROGRESS("进行中"),
    PAUSED("暂停"),
    COMPLETED("已完成");

    private final String description;

    ProgressStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
} 