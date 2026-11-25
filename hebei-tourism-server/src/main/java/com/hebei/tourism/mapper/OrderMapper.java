package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.Order;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface OrderMapper {
    Order findById(Long id);
    Order findByOrderNo(String orderNo);
    List<Order> findList(@Param("userId") Long userId, @Param("merchantId") Long merchantId,
                         @Param("status") String status, @Param("productType") String productType,
                         @Param("keyword") String keyword);
    int insert(Order order);
    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("payTime") java.util.Date payTime, @Param("verifyTime") java.util.Date verifyTime,
                     @Param("refundTime") java.util.Date refundTime, @Param("cancelTime") java.util.Date cancelTime,
                     @Param("refundReason") String refundReason);
    int count();
    int countByStatus(String status);
    int countByMerchant(Long merchantId);
    List<Map<String, Object>> countByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    List<Map<String, Object>> sumRevenueByMerchant();
    List<Map<String, Object>> countByProductType();
    java.math.BigDecimal sumTotalRevenue();
    java.math.BigDecimal sumRevenueByMerchantId(Long merchantId);
    List<Order> findTimeoutOrders();
}
