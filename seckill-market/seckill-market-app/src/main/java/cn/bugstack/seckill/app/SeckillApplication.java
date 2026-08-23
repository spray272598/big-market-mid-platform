package cn.bugstack.seckill.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 秒杀微服务启动类
 */
@SpringBootApplication(scanBasePackages = {"cn.bugstack.seckill", "cn.bugstack.types"})
@EnableDiscoveryClient
@MapperScan("cn.bugstack.seckill.infrastructure.dao")
@EnableScheduling
public class SeckillApplication {

    public static void main(String[] args) {
        SpringApplication.run(SeckillApplication.class, args);
    }
}