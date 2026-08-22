package cn.bugstack.groupbuy.trigger.http;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 拼团回调接收测试端
 * <p>
 * 用于本地/联调验证 notify_task HTTP 回调链路：调用方配置 notifyUrl 指向本接口，
 * 收到回调后返回字符串 "success"（与 NotifyTaskHTTPEnumVO.SUCCESS.getCode() 对应），
 * TradeTaskService 据此将 notify_task 标记为完成。
 */
@Slf4j
@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/gbm/notify/")
public class GroupBuyNotifyController {

    /**
     * 模拟成功回调：返回字符串 "success"
     */
    @PostMapping(value = "test")
    public String notifyTest(@RequestBody Map<String, Object> body) {
        log.info("拼团回调接收测试端 收到回调 body:{}", body);
        return "success";
    }

    /**
     * 模拟失败回调：返回字符串 "error"，用于验证重试/失败状态更新逻辑
     */
    @PostMapping(value = "error")
    public String notifyError(@RequestBody Map<String, Object> body) {
        log.info("拼团回调接收测试端 模拟失败回调 body:{}", body);
        return "error";
    }

}
