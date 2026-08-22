package cn.bugstack.groupbuy.domain.design.chain;

/**
 * 责任链节点抽象类，提供 next 链接能力
 */
public abstract class AbstractLogicHandler<I, D, O> implements ILogicHandler<I, D, O> {

    private ILogicHandler<I, D, O> nextHandler;

    public void setNext(ILogicHandler<I, D, O> nextHandler) {
        this.nextHandler = nextHandler;
    }

    @Override
    public O next(I requestParameter, D dynamicContext) throws Exception {
        if (null == nextHandler) {
            return null;
        }
        return nextHandler.apply(requestParameter, dynamicContext);
    }

}
