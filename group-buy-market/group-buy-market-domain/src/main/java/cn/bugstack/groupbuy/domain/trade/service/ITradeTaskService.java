package cn.bugstack.groupbuy.domain.trade.service;

import cn.bugstack.groupbuy.domain.trade.model.entity.NotifyTaskEntity;

import java.util.Map;

/**
 * 交易任务（MQ/HTTP）服务接口
 * <p>
 * 阶段③补全：支持按全量未执行任务、按 teamId、按单个 notifyTaskEntity 三种方式触发回调通知。
 */
public interface ITradeTaskService {

    /**
     * 执行所有未执行回调通知任务（由定时任务调用）
     */
    Map<String, Integer> execNotifyJob() throws Exception;

    /**
     * 执行指定组队的未执行回调通知任务
     */
    Map<String, Integer> execNotifyJob(String teamId) throws Exception;

    /**
     * 执行单个回调通知任务（由结算/退款服务异步触发）
     */
    Map<String, Integer> execNotifyJob(NotifyTaskEntity notifyTaskEntity) throws Exception;

}
