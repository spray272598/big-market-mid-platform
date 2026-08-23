package cn.bugstack.groupbuy.domain.design.chain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 责任链单元测试
 */
class BusinessLinkedListTest {

    @Test
    void shouldExecuteAllHandlers_inOrder() throws Exception {
        List<Integer> order = new ArrayList<>();

        AbstractLogicHandler<String, String, String> handler1 = new TestHandler("H1", order);
        AbstractLogicHandler<String, String, String> handler2 = new TestHandler("H2", order);
        // 最后一个处理器返回自身结果，不调用 next
        AbstractLogicHandler<String, String, String> handler3 = new FinalHandler("H3", order);

        BusinessLinkedList<String, String, String> chain = new BusinessLinkedList<>("test-chain", handler1, handler2, handler3);

        String result = chain.apply("input", "context");

        assertThat(result).isEqualTo("H3-done");
        assertThat(order).containsExactly(1, 2, 3);
    }

    @Test
    void shouldReturnNull_whenNoHandlers() throws Exception {
        BusinessLinkedList<String, String, String> chain = new BusinessLinkedList<>("empty-chain");

        String result = chain.apply("input", "context");

        assertThat(result).isNull();
    }

    @Test
    void shouldStopChain_whenHandlerReturnsNull() throws Exception {
        List<Integer> order = new ArrayList<>();

        AbstractLogicHandler<String, String, String> handler1 = new TestHandler("H1", order);
        AbstractLogicHandler<String, String, String> stopHandler = new StopHandler<>();
        AbstractLogicHandler<String, String, String> handler3 = new TestHandler("H3", order);

        BusinessLinkedList<String, String, String> chain = new BusinessLinkedList<>("stop-chain", handler1, stopHandler, handler3);

        String result = chain.apply("input", "context");

        assertThat(result).isNull();
        assertThat(order).containsExactly(1);
    }

    @Test
    void shouldReturnChainName() {
        BusinessLinkedList<String, String, String> chain = new BusinessLinkedList<>("my-chain");

        assertThat(chain.getName()).isEqualTo("my-chain");
    }

    /**
     * 中间处理器：处理后继续传递给下一个处理器
     */
    static class TestHandler extends AbstractLogicHandler<String, String, String> {
        private final String name;
        private final List<Integer> order;

        TestHandler(String name, List<Integer> order) {
            this.name = name;
            this.order = order;
        }

        @Override
        public String apply(String requestParameter, String dynamicContext) throws Exception {
            int index = order.size() + 1;
            order.add(index);
            // 处理后继续传递，返回链中后续的结果
            return next(requestParameter, dynamicContext);
        }
    }

    /**
     * 最后一个处理器：处理后返回自身结果
     */
    static class FinalHandler extends AbstractLogicHandler<String, String, String> {
        private final String name;
        private final List<Integer> order;

        FinalHandler(String name, List<Integer> order) {
            this.name = name;
            this.order = order;
        }

        @Override
        public String apply(String requestParameter, String dynamicContext) throws Exception {
            int index = order.size() + 1;
            order.add(index);
            // 最后一个节点返回自身结果
            return name + "-done";
        }
    }

    /**
     * 停止处理器：返回空值来中断链
     */
    static class StopHandler<I, D, O> extends AbstractLogicHandler<I, D, O> {
        @Override
        public O apply(I requestParameter, D dynamicContext) throws Exception {
            return null;
        }
    }
}
