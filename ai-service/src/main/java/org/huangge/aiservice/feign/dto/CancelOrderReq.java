package org.huangge.aiservice.feign.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 调用 order-service 取消订单接口的请求体。
 *
 * <p>只传 orderId，其余字段保持默认即可；order-service 的 cancelOrder
 * 只读取 UpdateOrderReq.orderId。</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelOrderReq {

    private String orderId;
}
