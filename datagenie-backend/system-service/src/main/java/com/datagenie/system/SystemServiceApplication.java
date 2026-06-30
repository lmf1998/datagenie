package com.datagenie.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 系统服务启动类
 */
@SpringBootApplication(scanBasePackages = {"com.datagenie"})
@MapperScan("com.datagenie.system.mapper")
public class SystemServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemServiceApplication.class, args);
        System.out.println("========================================");
        System.out.println("  问数精灵 - 系统服务启动成功");
        System.out.println("  默认账号: admin / admin123");
        System.out.println("========================================");
    }
}
