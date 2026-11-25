package com.hebei.tourism.service;

import com.hebei.tourism.mapper.*;
import com.hebei.tourism.entity.MerchantInfo;
import com.hebei.tourism.entity.Order;
import com.hebei.tourism.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class DashboardService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ScenicSpotMapper scenicSpotMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private MerchantInfoMapper merchantInfoMapper;
    @Autowired
    private ReviewMapper reviewMapper;
    @Autowired
    private ComplaintMapper complaintMapper;
    @Autowired
    private NewsMapper newsMapper;
    @Autowired
    private ProductMapper productMapper;

    /**
     * 管理员仪表盘数据 — 返回扁平结构供前端直接使用
     */
    public Map<String, Object> adminDashboard() {
        Map<String, Object> data = new HashMap<>();

        // 统计卡片 — 扁平键
        data.put("totalUsers", userMapper.countByRole("TOURIST"));
        data.put("totalMerchants", userMapper.countByRole("MERCHANT"));
        data.put("totalScenic", scenicSpotMapper.count());
        data.put("totalOrders", orderMapper.count());
        data.put("totalRevenue", orderMapper.sumTotalRevenue());
        data.put("pendingAudit", merchantInfoMapper.countByAuditStatus("PENDING"));
        data.put("pendingComplaints", complaintMapper.countByStatus("PENDING"));

        // 近7天订单/收入趋势（补齐无数据日期为0）
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -6);
        String startDate = String.format("%tF", cal);
        String endDate = String.format("%tF", new Date());
        List<Map<String, Object>> trend = orderMapper.countByDateRange(startDate, endDate);

        Map<String, Map<String, Object>> trendByDate = new HashMap<>();
        for (Map<String, Object> row : trend) {
            trendByDate.put(String.valueOf(row.get("date")), row);
        }

        List<Map<String, Object>> orderTrend = new ArrayList<>();
        List<Map<String, Object>> revenueTrend = new ArrayList<>();
        Calendar pointer = Calendar.getInstance();
        pointer.add(Calendar.DAY_OF_MONTH, -6);
        for (int i = 0; i < 7; i++) {
            String day = String.format("%tF", pointer);
            Map<String, Object> row = trendByDate.get(day);

            Map<String, Object> orderItem = new HashMap<>();
            orderItem.put("name", day);
            orderItem.put("value", row == null || row.get("count") == null ? 0 : row.get("count"));
            orderTrend.add(orderItem);

            Map<String, Object> revenueItem = new HashMap<>();
            revenueItem.put("name", day);
            revenueItem.put("value", row == null || row.get("revenue") == null ? BigDecimal.ZERO : row.get("revenue"));
            revenueTrend.add(revenueItem);

            pointer.add(Calendar.DAY_OF_MONTH, 1);
        }
        data.put("orderTrend", orderTrend);
        data.put("revenueTrend", revenueTrend);

        // 城市景点分布
        data.put("cityDist", scenicSpotMapper.countByCity());

        // 订单状态分布 [{name,value}]
        List<Map<String, Object>> orderStatusDist = new ArrayList<>();
        addStatusItem(orderStatusDist, "待支付", orderMapper.countByStatus("PENDING"));
        addStatusItem(orderStatusDist, "已支付", orderMapper.countByStatus("PAID"));
        addStatusItem(orderStatusDist, "已核销", orderMapper.countByStatus("VERIFIED"));
        addStatusItem(orderStatusDist, "已退款", orderMapper.countByStatus("REFUNDED"));
        addStatusItem(orderStatusDist, "已取消", orderMapper.countByStatus("CANCELLED"));
        data.put("orderStatusDist", orderStatusDist);

        // 用户角色分布
        List<Map<String, Object>> userRoleDist = new ArrayList<>();
        addStatusItem(userRoleDist, "游客", userMapper.countByRole("TOURIST"));
        addStatusItem(userRoleDist, "商家", userMapper.countByRole("MERCHANT"));
        addStatusItem(userRoleDist, "管理员", userMapper.countByRole("ADMIN"));
        data.put("userRoleDist", userRoleDist);

        // 商家类型分布
        data.put("merchantTypeDist", merchantInfoMapper.countByBusinessType());

        // 景点评分TOP10
        data.put("scenicRating", scenicSpotMapper.topRatedWithName(10));

        return data;
    }

    private void addStatusItem(List<Map<String, Object>> list, String name, int value) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("value", value);
        list.add(m);
    }

    /**
     * 商家仪表盘数据
     */
    public Map<String, Object> merchantDashboard(Long userId) {
        Map<String, Object> data = new HashMap<>();

        MerchantInfo merchant = merchantInfoMapper.findByUserId(userId);
        if (merchant == null) {
            data.put("totalOrders", 0);
            data.put("totalRevenue", BigDecimal.ZERO);
            data.put("onSaleProducts", 0);
            data.put("todayOrders", 0);
            data.put("orderTrend", new ArrayList<>());
            data.put("productSales", new ArrayList<>());
            return data;
        }

        Long merchantId = merchant.getId();
        List<Order> orderList = orderMapper.findList(null, merchantId, null, null, null);
        List<Product> onSaleList = productMapper.findList(merchantId, null, 1, null, null);

        int totalOrders = orderList == null ? 0 : orderList.size();
        BigDecimal totalRevenue = orderMapper.sumRevenueByMerchantId(merchantId);
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;

        int todayOrders = 0;
        Map<String, Integer> dateCountMap = new LinkedHashMap<>();
        Map<String, Integer> productTypeCountMap = new HashMap<>();

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        for (int i = 6; i >= 0; i--) {
            Calendar d = (Calendar) cal.clone();
            d.add(Calendar.DAY_OF_MONTH, -i);
            dateCountMap.put(fmt.format(d.getTime()), 0);
        }
        String today = fmt.format(new Date());

        if (orderList != null) {
            for (Order o : orderList) {
                if (o.getCreateTime() != null) {
                    String d = fmt.format(o.getCreateTime());
                    if (dateCountMap.containsKey(d)) {
                        dateCountMap.put(d, dateCountMap.get(d) + 1);
                    }
                    if (today.equals(d)) todayOrders++;
                }
                String productType = o.getProductType() == null ? "OTHER" : o.getProductType();
                productTypeCountMap.put(productType, productTypeCountMap.getOrDefault(productType, 0) + 1);
            }
        }

        List<Map<String, Object>> orderTrend = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : dateCountMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", entry.getKey());
            item.put("count", entry.getValue());
            orderTrend.add(item);
        }

        List<Map<String, Object>> productSales = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : productTypeCountMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", "TICKET".equals(entry.getKey()) ? "门票" : ("ROOM".equals(entry.getKey()) ? "房型" : entry.getKey()));
            item.put("count", entry.getValue());
            productSales.add(item);
        }

        data.put("totalOrders", totalOrders);
        data.put("totalRevenue", totalRevenue);
        data.put("onSaleProducts", onSaleList == null ? 0 : onSaleList.size());
        data.put("todayOrders", todayOrders);
        data.put("orderTrend", orderTrend);
        data.put("productSales", productSales);
        return data;
    }
}
