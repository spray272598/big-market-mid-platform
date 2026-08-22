package cn.bugstack.groupbuy.infrastructure.dao;

import cn.bugstack.groupbuy.infrastructure.dao.po.NotifyTask;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 回调任务 DAO
 */
@Mapper
public interface INotifyTaskDao {

    /** 写入回调任务 */
    void insert(NotifyTask notifyTask);

    /** 查询未执行的回调任务列表 */
    List<NotifyTask> queryUnExecutedNotifyTaskList();

    /** 根据组队ID查询未执行回调任务 */
    NotifyTask queryUnExecutedNotifyTaskByTeamId(String teamId);

    /** 更新回调任务状态为成功 */
    int updateNotifyTaskStatusSuccess(NotifyTask notifyTask);

    /** 更新回调任务状态为失败 */
    int updateNotifyTaskStatusError(NotifyTask notifyTask);

    /** 更新回调任务状态为重试 */
    int updateNotifyTaskStatusRetry(NotifyTask notifyTask);

}
