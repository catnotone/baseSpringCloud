package org.huangge.aiservice.feign;

import org.huangge.aiservice.feign.dto.CancelOrderReq;
import org.huangge.common.config.BaseRes;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * order-service 的 Feign 客户端。
 *
 * <p>通过 Nacos 服务发现按服务名 order-service 负载均衡，
 * 对应 order-service 的 {@code PUT /Order/cancelOrder} 接口。</p>
 */
@FeignClient(name = "order-service")
public interface OrderFeignClient {

    /**
     * 取消订单。
     *
     * @param req 仅需携带订单 ID
     * @return order-service 统一返回体，data 为取消是否成功
     */
    @PutMapping("Order/cancelOrder")
    BaseRes<Boolean> cancelOrder(@RequestBody CancelOrderReq req);
}
