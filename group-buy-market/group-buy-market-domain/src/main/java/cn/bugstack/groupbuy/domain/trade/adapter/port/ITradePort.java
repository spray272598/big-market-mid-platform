package cn.bugstack.groupbuy.domain.trade.adapter.port;

import cn.bugstack.groupbuy.domain.trade.model.entity.NotifyTaskEntity;

/**
 * 交易对外回调端口
 * <p>
 * 由基础设施层实现，根据 notifyTask.notifyType 选择 HTTP 或 MQ 方式发起回调。
 */
public interface ITradePort {

    /**
     * 拼团回调通知
     *
     * @param notifyTask 通知任务实体
     * @return 回调结果：success / error / null（空执行）
     */
    String groupBuyNotify(NotifyTaskEntity notifyTask) throws Exception;

}
