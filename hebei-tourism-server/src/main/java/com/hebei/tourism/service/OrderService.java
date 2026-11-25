package com.hebei.tourism.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Message;
import com.hebei.tourism.entity.Order;
import com.hebei.tourism.entity.Product;
import com.hebei.tourism.mapper.MessageMapper;
import com.hebei.tourism.mapper.OrderMapper;
import com.hebei.tourism.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private MessageMapper messageMapper;

    @Transactional
    public Result<Order> createOrder(Order order) {
        // 查产品
        Product product = productMapper.findById(order.getProductId());
        if (product == null) return Result.error("产品不存在");
        if (product.getStatus() != 1) return Result.error("产品已下架");
        if (product.getStock() < order.getQuantity()) return Result.error("库存不足");

        // 生成订单号
        String prefix = "TICKET".equals(product.getType()) ? "T" : "H";
        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String orderNo = prefix + dateStr + String.format("%04d", new Random().nextInt(10000));

        order.setOrderNo(orderNo);
        order.setMerchantId(product.getMerchantId());
        order.setProductName(product.getName());
        order.setProductType(product.getType());
        order.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(order.getQuantity())));
        order.setStatus("PENDING");

        orderMapper.insert(order);

        // 扣减库存
        productMapper.updateStock(product.getId(), product.getStock() - order.getQuantity());

        return Result.success("订单创建成功", order);
    }

    @Transactional
    public Result<String> pay(Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (!"PENDING".equals(order.getStatus())) return Result.error("订单状态不可支付");

        orderMapper.updateStatus(orderId, "PAID", new Date(), null, null, null, null);

        // 发送消息
        sendMessage(order.getUserId(), "订单支付成功",
                "您的订单" + order.getOrderNo() + "已支付成功，" + order.getProductName() + "x" + order.getQuantity() +
                        "，合计" + order.getTotalPrice() + "元。祝您旅途愉快！", "ORDER");

        return Result.success("支付成功");
    }

    @Transactional
    public Result<String> cancel(Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (!"PENDING".equals(order.getStatus())) return Result.error("仅待支付订单可取消");

        orderMapper.updateStatus(orderId, "CANCELLED", null, null, null, new Date(), null);

        // 恢复库存
        Product product = productMapper.findById(order.getProductId());
        if (product != null) {
            productMapper.updateStock(product.getId(), product.getStock() + order.getQuantity());
        }

        return Result.success("订单已取消");
    }

    @Transactional
    public Result<String> verify(Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (!"PAID".equals(order.getStatus())) return Result.error("该订单无法核销，当前状态：" + order.getStatus());

        orderMapper.updateStatus(orderId, "VERIFIED", null, new Date(), null, null, null);

        sendMessage(order.getUserId(), "订单已核销",
                "您的订单" + order.getOrderNo() + "已成功核销，欢迎下次光临！", "ORDER");

        return Result.success("核销成功");
    }

    @Transactional
    public Result<String> applyRefund(Long orderId, String reason) {
        Order order = orderMapper.findById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (!"PAID".equals(order.getStatus())) return Result.error("仅已支付订单可申请退款");

        orderMapper.updateStatus(orderId, "REFUNDED", null, null, new Date(), null, reason);

        // 恢复库存
        Product product = productMapper.findById(order.getProductId());
        if (product != null) {
            productMapper.updateStock(product.getId(), product.getStock() + order.getQuantity());
        }

        sendMessage(order.getUserId(), "退款成功",
                "您的订单" + order.getOrderNo() + "退款已成功处理，退款金额" + order.getTotalPrice() + "元将原路退回。", "ORDER");

        return Result.success("退款成功");
    }

    public PageResult<Order> list(Long userId, Long merchantId, String status, String productType, String keyword, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Order> list = orderMapper.findList(userId, merchantId, status, productType, keyword);
        PageInfo<Order> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    public Result<Order> detail(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) return Result.error("订单不存在");
        return Result.success(order);
    }

    // 每分钟检查超时订单
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void cancelTimeoutOrders() {
        List<Order> timeoutOrders = orderMapper.findTimeoutOrders();
        for (Order order : timeoutOrders) {
            orderMapper.updateStatus(order.getId(), "CANCELLED", null, null, null, new Date(), null);
            Product product = productMapper.findById(order.getProductId());
            if (product != null) {
                productMapper.updateStock(product.getId(), product.getStock() + order.getQuantity());
            }
        }
    }

    private void sendMessage(Long userId, String title, String content, String type) {
        Message msg = new Message();
        msg.setUserId(userId);
        msg.setTitle(title);
        msg.setContent(content);
        msg.setType(type);
        messageMapper.insert(msg);
    }
}
