package cn.bugstack.groupbuy.domain.design.chain;

/**
 * 责任链节点接口
 *
 * @param <I> 请求参数类型
 * @param <D> 动态上下文类型
 * @param <O> 返回结果类型
 */
public interface ILogicHandler<I, D, O> {

    /**
     * 处理当前节点逻辑
     */
    O apply(I requestParameter, D dynamicContext) throws Exception;

    /**
     * 调用下一个节点
     */
    O next(I requestParameter, D dynamicContext) throws Exception;

}
