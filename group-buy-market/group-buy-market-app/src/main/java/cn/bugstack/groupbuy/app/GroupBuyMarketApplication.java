package cn.bugstack.groupbuy.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 拼团微服务启动类
 */
@SpringBootApplication(scanBasePackages = {"cn.bugstack.groupbuy", "cn.bugstack.types"})
@EnableDiscoveryClient
@MapperScan("cn.bugstack.groupbuy.infrastructure.dao")
@EnableScheduling
public class GroupBuyMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(GroupBuyMarketApplication.class, args);
    }
}