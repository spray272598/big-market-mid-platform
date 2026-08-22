package cn.bugstack.groupbuy.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 拼团微服务启动类
 */
@SpringBootApplication(scanBasePackages = "cn.bugstack.groupbuy")
@EnableScheduling
public class GroupBuyMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(GroupBuyMarketApplication.class, args);
    }
}