package com.vehicle.maintenance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * 车辆维修管理系统主启动类
 * 
 * @author Vehicle Maintenance System
 * @date 2024-01-01
 */
@SpringBootApplication
@EnableJpaAuditing
public class VehicleMaintenanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(VehicleMaintenanceApplication.class, args);
        System.out.println("========================================");
        System.out.println("车辆维修管理系统启动成功！");
        System.out.println("API文档地址: http://localhost:8080/api/swagger-ui.html");
        System.out.println("========================================");
    }
} 