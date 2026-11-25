package com.hebei.tourism.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Order;
import com.hebei.tourism.entity.Product;
import com.hebei.tourism.entity.Review;
import com.hebei.tourism.mapper.OrderMapper;
import com.hebei.tourism.mapper.ProductMapper;
import com.hebei.tourism.mapper.ReviewMapper;
import com.hebei.tourism.mapper.ScenicSpotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;
    @Autowired
    private ScenicSpotMapper scenicSpotMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ProductMapper productMapper;

    public Result<String> add(Review review) {
        if (review.getOrderId() == null) return Result.error("仅支持对订单进行评价");
        if (review.getRating() == null || review.getRating() < 1 || review.getRating() > 5) {
            return Result.error("评分范围应为1-5");
        }
        if (reviewMapper.countByOrderId(review.getOrderId()) > 0) {
            return Result.error("该订单已评价，请勿重复提交");
        }

        Order order = orderMapper.findById(review.getOrderId());
        if (order == null) return Result.error("订单不存在");
        if (!order.getUserId().equals(review.getUserId())) return Result.error("无权评价该订单");
        if (!"VERIFIED".equals(order.getStatus())) return Result.error("仅已核销订单可评价");

        review.setMerchantId(order.getMerchantId());
        if ("TICKET".equals(order.getProductType())) {
            Product product = productMapper.findById(order.getProductId());
            if (product == null || product.getScenicSpotId() == null) {
                return Result.error("订单关联景点不存在，无法评价");
            }
            review.setTargetType("SCENIC");
            review.setTargetId(product.getScenicSpotId());
        } else {
            review.setTargetType("HOTEL");
            review.setTargetId(order.getMerchantId());
        }

        if (review.getStatus() == null) review.setStatus(1);
        reviewMapper.insert(review);
        // 更新景点评分
        if ("SCENIC".equals(review.getTargetType())) {
            updateScenicRating(review.getTargetId());
        }
        return Result.success("评价发布成功");
    }

    public Result<String> update(Review review) {
        reviewMapper.update(review);
        return Result.success("评价更新成功");
    }

    public Result<String> delete(Long id) {
        Review review = reviewMapper.findById(id);
        if (review != null) {
            reviewMapper.delete(id);
            if ("SCENIC".equals(review.getTargetType())) {
                updateScenicRating(review.getTargetId());
            }
        }
        return Result.success("评价已删除");
    }

    public Result<String> updateStatus(Long id, Integer status) {
        reviewMapper.updateStatus(id, status);
        return Result.success(status == 1 ? "评价已恢复" : "评价已屏蔽");
    }

    public PageResult<Review> list(String targetType, Long targetId, Long merchantId, Long userId,
                                    Integer rating, String keyword, Integer status, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Review> list = reviewMapper.findList(targetType, targetId, merchantId, userId, rating, keyword, status);
        PageInfo<Review> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    private void updateScenicRating(Long scenicSpotId) {
        Map<String, Object> result = reviewMapper.avgRatingByTarget("SCENIC", scenicSpotId);
        if (result != null && result.get("avgRating") != null) {
            java.math.BigDecimal avgRating = new java.math.BigDecimal(result.get("avgRating").toString())
                    .setScale(1, java.math.RoundingMode.HALF_UP);
            int count = Integer.parseInt(result.get("count").toString());
            scenicSpotMapper.updateRating(scenicSpotId, avgRating, count);
        }
    }
}
