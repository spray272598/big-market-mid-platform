package cn.bugstack.groupbuy.domain.trade.service.task;

import cn.bugstack.groupbuy.domain.trade.adapter.port.ITradePort;
import cn.bugstack.groupbuy.domain.trade.adapter.repository.ITradeRepository;
import cn.bugstack.groupbuy.domain.trade.model.entity.NotifyTaskEntity;
import cn.bugstack.groupbuy.domain.trade.service.ITradeTaskService;
import cn.bugstack.groupbuy.types.enums.NotifyTaskHTTPEnumVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 交易任务服务（阶段③真实实现：HTTP/MQ 回调 + notify_task 状态更新）
 * <p>
 * 回调结果判定：
 * - success -> updateNotifyTaskStatusSuccess
 * - error   -> notifyCount > 4 时 updateNotifyTaskStatusError，否则 updateNotifyTaskStatusRetry
 * - null    -> 未抢到锁或未实现，跳过本次（不更新数据库，等待下一次兜底）
 */
@Slf4j
@Service
public class TradeTaskService implements ITradeTaskService {

    /** 失败重试上限：超过该次数后置为永久失败 */
    private static final int MAX_RETRY_COUNT = 4;

    @Resource
    private ITradeRepository repository;

    @Resource
    private ITradePort port;

    @Override
    public Map<String, Integer> execNotifyJob() throws Exception {
        log.info("拼团交易-执行回调通知任务(全量)");
        List<NotifyTaskEntity> notifyTaskEntityList = repository.queryUnExecutedNotifyTaskList();
        return execNotifyJob(notifyTaskEntityList);
    }

    @Override
    public Map<String, Integer> execNotifyJob(String teamId) throws Exception {
        log.info("拼团交易-执行回调通知任务(指定组队) teamId:{}", teamId);
        List<NotifyTaskEntity> notifyTaskEntityList = repository.queryUnExecutedNotifyTaskList(teamId);
        return execNotifyJob(notifyTaskEntityList);
    }

    @Override
    public Map<String, Integer> execNotifyJob(NotifyTaskEntity notifyTaskEntity) throws Exception {
        log.info("拼团交易-执行回调通知任务(单条) teamId:{} uuid:{}",
                notifyTaskEntity.getTeamId(), notifyTaskEntity.getUuid());
        return execNotifyJob(Collections.singletonList(notifyTaskEntity));
    }

    private Map<String, Integer> execNotifyJob(List<NotifyTaskEntity> notifyTaskEntityList) throws Exception {
        int successCount = 0;
        int errorCount = 0;
        int retryCount = 0;

        for (NotifyTaskEntity notifyTask : notifyTaskEntityList) {
            // 调用端口发起回调，返回 success / error / null
            String response = port.groupBuyNotify(notifyTask);

            if (NotifyTaskHTTPEnumVO.SUCCESS.getCode().equals(response)) {
                int updateCount = repository.updateNotifyTaskStatusSuccess(notifyTask);
                if (1 == updateCount) {
                    successCount++;
                }
            } else if (NotifyTaskHTTPEnumVO.ERROR.getCode().equals(response)) {
                if (notifyTask.getNotifyCount() > MAX_RETRY_COUNT) {
                    int updateCount = repository.updateNotifyTaskStatusError(notifyTask);
                    if (1 == updateCount) {
                        errorCount++;
                    }
                } else {
                    int updateCount = repository.updateNotifyTaskStatusRetry(notifyTask);
                    if (1 == updateCount) {
                        retryCount++;
                    }
                }
            }
            // response == null: 未抢到锁或 MQ 未实现，跳过本次不更新数据库
        }

        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put("waitCount", notifyTaskEntityList.size());
        resultMap.put("successCount", successCount);
        resultMap.put("errorCount", errorCount);
        resultMap.put("retryCount", retryCount);
        return resultMap;
    }

}
