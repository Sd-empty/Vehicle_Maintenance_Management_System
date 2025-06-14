package com.vehicle.maintenance.entity.enums;

/**
 * 维修人员状态枚举
 */
public enum MechanicStatus {
    /**
     * 可用
     */
    AVAILABLE("可用"),
    
    /**
     * 忙碌
     */
    BUSY("忙碌");
    
    private final String description;
    
    MechanicStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
} 