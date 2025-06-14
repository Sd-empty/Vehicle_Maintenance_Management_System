package com.vehicle.maintenance.entity.enums;

/**
 * 工单状态枚举
 */
public enum OrderStatus {
    /**
     * 待处理
     */
    PENDING("待处理"),
    
    /**
     * 已分配
     */
    ASSIGNED("已分配"),
    
    /**
     * 进行中
     */
    IN_PROGRESS("进行中"),
    
    /**
     * 已完成
     */
    COMPLETED("已完成"),
    
    /**
     * 已取消
     */
    CANCELLED("已取消");
    
    private final String description;
    
    OrderStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
} 