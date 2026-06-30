package com.datagenie.query;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 问数服务启动类
 */
@SpringBootApplication(scanBasePackages = {"com.datagenie"})
@MapperScan("com.datagenie.query.mapper")
public class QueryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(QueryServiceApplication.class, args);
        System.out.println("========================================");
        System.out.println("  问数精灵 - 问数服务启动成功");
        System.out.println("  API文档: http://localhost:8082/doc.html");
        System.out.println("========================================");
    }
}
