package org.huangge.controller.Req.Order;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 *  保存请求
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
public class SaveOrderReq implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    @Size(max = 255, message = "用户ID长度非法")
    @TableField("user_id")
    private String userId;

    /**
     * 下单时间
     */
    @TableField("order_time")
    private String orderTime;

    /**
     * 支付时间
     */
    @TableField("pay_time")
    private String payTime;

    /**
     * 支付状态 1：待支付 2：已支付 3：已过期 
     */
    @TableField("pay_status")
    private Integer payStatus;

    /**
     * 支付方式 1：微信 2：支付宝
     */
    @TableField("type")
    private Integer type;

    /**
     * 订单过期时间
     */
    @TableField("out_time")
    private String outTime;







}
