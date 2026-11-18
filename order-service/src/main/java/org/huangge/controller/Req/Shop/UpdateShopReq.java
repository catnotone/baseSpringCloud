package org.huangge.controller.Req.Shop;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import org.huangge.config.common.QueryMethodWrapper;
import org.huangge.config.common.QueryType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
@TableName("shop")
public class UpdateShopReq implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    @QueryMethodWrapper(method = QueryType.EQ, value = "shop_id")
    @TableField("shop_id")
    private String shopId;

    /**
     * 商品名称
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "shop_name")
    @TableField("shop_name")
    private String shopName;

    /**
     * 商品描述
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "shop_describtion")
    @TableField("shop_describtion")
    private String shopDescribtion;

    /**
     * 商品价格
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "shop_price")
    @TableField("shop_price")
    private BigDecimal shopPrice;

    /**
     * 商品库存
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "shop_inventory")
    @TableField("shop_inventory")
    private Integer shopInventory;

    /**
     * 上架时间
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "up_time")
    @TableField("up_time")
    private Date upTime;

    /**
     * 下架时间
     */
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "down_time")
    @TableField("down_time")
    private Date downTime;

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
