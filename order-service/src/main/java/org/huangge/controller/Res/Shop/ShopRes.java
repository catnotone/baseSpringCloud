package org.huangge.controller.Res.Shop;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * <p>
 *  返回对象
 * </p>
 *
 * @author huangge
 * @since 2026-11-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopRes implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    private String shopId;

    /**
     * 商品名称
     */
    private String shopName;

    /**
     * 商品描述
     */
    private String shopDescribtion;

    /**
     * 商品价格
     */
    private BigDecimal shopPrice;

    /**
     * 商品库存
     */
    private Integer shopInventory;

    /**
     * 上架时间
     */
    private String upTime;

    /**
     * 下架时间
     */
    private String downTime;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 更新时间
     */
    private String updateTime;

    /**
     * 是否删除 1：是 2：否
     */
    private Integer isDelete;

}
