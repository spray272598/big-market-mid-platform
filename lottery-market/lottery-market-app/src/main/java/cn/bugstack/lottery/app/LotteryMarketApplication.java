package cn.bugstack.lottery.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 抽奖微服务启动类
 */
@SpringBootApplication(scanBasePackages = "cn.bugstack.lottery")
@EnableDiscoveryClient
@EnableScheduling
@MapperScan("cn.bugstack.lottery.infrastructure.dao")
public class LotteryMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(LotteryMarketApplication.class, args);
    }
}