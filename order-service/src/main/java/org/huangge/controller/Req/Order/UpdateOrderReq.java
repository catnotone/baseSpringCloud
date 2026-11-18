package org.huangge.controller.Req.Order;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.huangge.common.config.QueryMethodWrapper;
import org.huangge.common.config.QueryType;

/**
 * <p>
 *  更新请求
 * </p>
 *
 * @author huangge
 * @since 2026-11-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("order")
public class UpdateOrderReq implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    @QueryMethodWrapper(method = QueryType.EQ, value = "order_id")
    @TableField("order_id")
    private String orderId;

    /**
     * 用户ID
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "user_id")
    @TableField("user_id")
    private String userId;

    /**
     * 下单时间
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "order_time")
    @TableField("order_time")
    private Date orderTime;

    /**
     * 支付时间
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "pay_time")
    @TableField("pay_time")
    private Date payTime;

    /**
     * 支付状态 1：待支付 2：已支付 3：已过期 
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "pay_status")
    @TableField("pay_status")
    private Integer payStatus;

    /**
     * 支付方式 1：微信 2：支付宝
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "type")
    @TableField("type")
    private Integer type;

    /**
     * 订单过期时间
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "out_time")
    @TableField("out_time")
    private Date outTime;

    /**
     * 创建时间
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "create_time")
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "update_time")
    @TableField("update_time")
    private Date updateTime;

    /**
     * 是否删除 1：是 2：否
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "is_delete")
    @TableField("is_delete")
    private Integer isDelete;

}
