package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.Review;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface ReviewMapper {
    Review findById(Long id);
    List<Review> findList(@Param("targetType") String targetType, @Param("targetId") Long targetId,
                          @Param("merchantId") Long merchantId, @Param("userId") Long userId,
                          @Param("rating") Integer rating, @Param("keyword") String keyword,
                          @Param("status") Integer status);
    int insert(Review review);
    int countByOrderId(Long orderId);
    int update(Review review);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int delete(Long id);
    int count();
    Map<String, Object> avgRatingByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);
    List<Map<String, Object>> countByRating();
}
