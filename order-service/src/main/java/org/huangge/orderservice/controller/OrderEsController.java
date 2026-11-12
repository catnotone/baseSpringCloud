package org.huangge.orderservice.controller;

import org.huangge.orderservice.es.OrderEsService;
import org.huangge.orderservice.es.model.OrderDoc;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 便于手工验证的 Elasticsearch CRUD 接口，风格与 OrderController 保持一致（返回 String）。
 * 示例：
 * POST /order/es/init
 * POST /order/es/ORD-2001?name=机械表&amount=1999&status=PAID
 * GET  /order/es/ORD-2001
 * PUT  /order/es/ORD-2001?status=SHIPPED
 * DELETE /order/es/ORD-2001
 * GET  /order/es/search?status=PAID&page=0&size=10
 * GET  /order/es/searchByName?name=耳机&page=0&size=10
 */
@RestController
@RequestMapping(value = "/order/es")
public class OrderEsController {

    private final OrderEsService orderEsService;

    public OrderEsController(OrderEsService orderEsService) {
        this.orderEsService = orderEsService;
    }

    /** 创建索引并一键灌入 6 条测试数据 */
    @PostMapping(value = "/init")
    public String init() {
        try {
            boolean created = orderEsService.createIndexIfNotExists();
            int loaded = orderEsService.loadSampleData();
            return "index " + OrderEsService.INDEX_NAME + (created ? " created" : " already existed")
                    + ", sample data loaded: " + loaded;
        } catch (Exception e) {
            return "init failed: " + e.getMessage();
        }
    }

    /** 写入/覆盖文档 */
    @PostMapping(value = "/{orderId}")
    public String save(@PathVariable("orderId") String orderId,
                       @RequestParam("name") String name,
                       @RequestParam("amount") double amount,
                       @RequestParam(value = "status", defaultValue = "CREATED") String status) {
        try {
            orderEsService.save(new OrderDoc(orderId, name, amount, status, System.currentTimeMillis()));
            return "saved: " + orderEsService.getById(orderId);
        } catch (Exception e) {
            return "save failed: " + e.getMessage();
        }
    }

    /** 按 id 查询 */
    @GetMapping(value = "/{orderId}")
    public String get(@PathVariable("orderId") String orderId) {
        try {
            OrderDoc doc = orderEsService.getById(orderId);
            return doc == null ? "not found: " + orderId : doc.toString();
        } catch (Exception e) {
            return "get failed: " + e.getMessage();
        }
    }

    /** 按 id 局部更新 */
    @PutMapping(value = "/{orderId}")
    public String update(@PathVariable("orderId") String orderId,
                         @RequestParam(value = "name", required = false) String name,
                         @RequestParam(value = "amount", required = false) Double amount,
                         @RequestParam(value = "status", required = false) String status) {
        try {
            OrderDoc doc = orderEsService.update(orderId, name, amount, status);
            return doc == null ? "not found: " + orderId : "updated: " + doc;
        } catch (Exception e) {
            return "update failed: " + e.getMessage();
        }
    }

    /** 按 id 删除 */
    @DeleteMapping(value = "/{orderId}")
    public String delete(@PathVariable("orderId") String orderId) {
        try {
            return orderEsService.deleteById(orderId) ? "deleted: " + orderId : "not found: " + orderId;
        } catch (Exception e) {
            return "delete failed: " + e.getMessage();
        }
    }

    /** term 条件查询 + 分页 + 金额倒序 */
    @GetMapping(value = "/search")
    public String search(@RequestParam(value = "status", defaultValue = "PAID") String status,
                         @RequestParam(value = "page", defaultValue = "0") int page,
                         @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            List<OrderDoc> docs = orderEsService.searchByStatus(status, page, size);
            return "status=" + status + ", page=" + page + ", size=" + size + ", hits=" + docs.size() + " " + docs;
        } catch (Exception e) {
            return "search failed: " + e.getMessage();
        }
    }

    /** match 全文查询 + 分页 + 创建时间倒序 */
    @GetMapping(value = "/searchByName")
    public String searchByName(@RequestParam("name") String name,
                               @RequestParam(value = "page", defaultValue = "0") int page,
                               @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            List<OrderDoc> docs = orderEsService.searchByName(name, page, size);
            return "name=" + name + ", page=" + page + ", size=" + size + ", hits=" + docs.size() + " " + docs;
        } catch (Exception e) {
            return "search failed: " + e.getMessage();
        }
    }
}
