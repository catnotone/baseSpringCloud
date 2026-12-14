package org.huangge.orderservice.controller;

import org.huangge.orderservice.controller.Req.Shop.ListShopReq;
import org.huangge.orderservice.controller.Req.Shop.SaveShopReq;
import org.huangge.orderservice.controller.Req.Shop.UpdateShopReq;
import org.huangge.orderservice.controller.Res.Shop.ShopRes;
import org.huangge.orderservice.service.IShopService;
import org.huangge.orderservice.config.common.BaseRes;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author huangge
 * @since 2026-11-16
 */
@Slf4j
@RestController
@RequestMapping("/Shop")
public class ShopController {

    @Resource
    public IShopService iShopService;

    /**
     * 保存
     */
    @PostMapping("/saveShop")
    public BaseRes saveShop(@Valid @RequestBody SaveShopReq reqEntity) {
        return BaseRes.Success(iShopService.saveShop(reqEntity));
    }

    /**
     * 根据主键删除
     */
    @DeleteMapping("/deleteShopById/{id}")
    public BaseRes deleteShopById(@PathVariable("id") Integer id) {
        return BaseRes.Success(iShopService.deleteShopById(id));
    }

    /**
     * 更新
     */
    @PutMapping("/updateShop")
    public BaseRes updateShop(@Valid @RequestBody UpdateShopReq reqEntity) {
        return BaseRes.Success(iShopService.updateShop(reqEntity));
    }

    /**
     * 分页列表
     */
    @PostMapping("/listShop")
    public BaseRes< List< ShopRes>> listShop(@RequestBody ListShopReq reqEntity) {
        return iShopService.listShop(reqEntity);
    }

    /**
     * 根据主键查询
     */
    @GetMapping("/getShopById/{id}")
    public BaseRes<ShopRes> getShopById(@PathVariable("id") Integer id) {
        return iShopService.getShopById(id);
    }
}
