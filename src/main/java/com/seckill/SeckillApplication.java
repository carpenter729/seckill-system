package com.seckill;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.seckill.mapper") // 扫描 MyBatis-Plus 的 Mapper 接口
public class SeckillApplication {

    public static void main(String[] args) {
        SpringApplication.run(SeckillApplication.class, args);
        System.out.println("=================================================");
        System.out.println("🚀 秒杀系统启动成功！");
        System.out.println("👉 1. 请先浏览器访问预热接口: http://localhost:8080/seckill/init");
        System.out.println("👉 2. 然后发起秒杀请求测试: POST http://localhost:8080/seckill/1?userId=1001");
        System.out.println("=================================================");
    }
}