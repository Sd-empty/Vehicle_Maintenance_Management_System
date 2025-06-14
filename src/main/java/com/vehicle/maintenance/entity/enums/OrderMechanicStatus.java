package com.vehicle.maintenance.entity.enums;

/**
 * 工单-维修人员关联状态枚举
 */
public enum OrderMechanicStatus {
    /**
     * 已分配
     */
    ASSIGNED("已分配"),
    
    /**
     * 已接受
     */
    ACCEPTED("已接受"),
    
    /**
     * 已拒绝
     */
    REJECTED("已拒绝"),
    
    /**
     * 已完成
     */
    COMPLETED("已完成");
    
    private final String description;
    
    OrderMechanicStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
} 