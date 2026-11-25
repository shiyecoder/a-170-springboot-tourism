package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Order;
import com.hebei.tourism.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/create")
    public Result<Order> create(@RequestBody Order order, HttpServletRequest request) {
        order.setUserId((Long) request.getAttribute("userId"));
        return orderService.createOrder(order);
    }

    @PutMapping("/pay/{id}")
    public Result<String> pay(@PathVariable Long id) {
        return orderService.pay(id);
    }

    @PutMapping("/cancel/{id}")
    public Result<String> cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }

    @PutMapping("/verify/{id}")
    public Result<String> verify(@PathVariable Long id) {
        return orderService.verify(id);
    }

    @PutMapping("/refund/{id}")
    public Result<String> refund(@PathVariable Long id, @RequestBody Map<String, String> params) {
        return orderService.applyRefund(id, params.get("reason"));
    }

    @GetMapping("/list")
    public Result<PageResult<Order>> list(@RequestParam(required = false) Long userId,
                                           @RequestParam(required = false) Long merchantId,
                                           @RequestParam(required = false) String status,
                                           @RequestParam(required = false) String productType,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(orderService.list(userId, merchantId, status, productType, keyword, pageNum, pageSize));
    }

    @GetMapping("/my")
    public Result<PageResult<Order>> myOrders(@RequestParam(required = false) String status,
                                               @RequestParam(required = false) String productType,
                                               @RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize,
                                               HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(orderService.list(userId, null, status, productType, null, pageNum, pageSize));
    }

    @GetMapping("/detail/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        return orderService.detail(id);
    }
}
