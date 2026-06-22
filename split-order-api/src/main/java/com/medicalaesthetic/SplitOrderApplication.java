package com.medicalaesthetic;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.medicalaesthetic"})
@MapperScan("com.medicalaesthetic.infrastructure.mapper")
@EnableAsync
@EnableScheduling
public class SplitOrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(SplitOrderApplication.class, args);
        System.out.println("====================================================");
        System.out.println("  医美集团咨询师业绩拆单服务启动成功！");
        System.out.println("  接口文档地址: http://localhost:8080/doc.html");
        System.out.println("  健康检查地址: http://localhost:8080/actuator/health");
        System.out.println("====================================================");
    }
}
