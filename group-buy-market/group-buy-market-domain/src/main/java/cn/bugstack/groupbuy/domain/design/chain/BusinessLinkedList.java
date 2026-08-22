package cn.bugstack.groupbuy.domain.design.chain;

/**
 * 责任链执行器，按顺序链接节点并执行
 */
public class BusinessLinkedList<I, D, O> {

    private final String name;
    private final AbstractLogicHandler<I, D, O> head;

    @SafeVarargs
    public BusinessLinkedList(String name, AbstractLogicHandler<I, D, O>... handlers) {
        this.name = name;
        if (handlers == null || handlers.length == 0) {
            this.head = null;
            return;
        }
        for (int i = 0; i < handlers.length - 1; i++) {
            handlers[i].setNext(handlers[i + 1]);
        }
        this.head = handlers[0];
    }

    public String getName() {
        return name;
    }

    public O apply(I requestParameter, D dynamicContext) throws Exception {
        if (null == head) {
            return null;
        }
        return head.apply(requestParameter, dynamicContext);
    }

}
