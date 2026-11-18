package org.huangge.controller;

import org.huangge.controller.Req.Shop.ListShopReq;
import org.huangge.controller.Req.Shop.SaveShopReq;
import org.huangge.controller.Req.Shop.UpdateShopReq;
import org.huangge.controller.Res.Shop.ShopRes;
import org.huangge.service.IShopService;
import org.huangge.config.common.BaseRes;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author huangge
 * @since 2026-11-17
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
    public BaseRes deleteShopById(@PathVariable("id") String id) {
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
    public BaseRes<ShopRes> getShopById(@PathVariable("id") String id) {
        return iShopService.getShopById(id);
    }

    /**
     * 从 Elasticsearch 检索商品（keyword 匹配名称/描述，为空则返回全部）
     */
    @GetMapping("/searchShop")
    public BaseRes<List<ShopRes>> searchShop(@RequestParam(value = "keyword", required = false) String keyword,
                                             @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                             @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return iShopService.searchShop(keyword, pageNum, pageSize);
    }
}
