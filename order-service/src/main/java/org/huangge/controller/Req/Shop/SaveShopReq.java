package org.huangge.controller.Req.Shop;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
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
@TableName("shop")
public class SaveShopReq implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 255, message = "商品名称长度非法")
    @TableField("shop_name")
    private String shopName;

    /**
     * 商品描述
     */
    @NotBlank(message = "商品描述不能为空")
    @Size(max = 255, message = "商品描述长度非法")
    @TableField("shop_describtion")
    private String shopDescribtion;

    /**
     * 商品价格
     */
    @TableField("shop_price")
    private BigDecimal shopPrice;

    /**
     * 商品库存
     */
    @TableField("shop_inventory")
    private Integer shopInventory;

    /**
     * 上架时间
     */
    @TableField("up_time")
    private Date upTime;

    /**
     * 下架时间
     */
    @TableField("down_time")
    private Date downTime;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;


}
