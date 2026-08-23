package cn.bugstack.types.mq.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyRefundMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private String orderId;
    private String teamId;
    private String userId;
    private String refundAmount;
    private String reason;
}