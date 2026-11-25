package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.ScenicSpot;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ScenicSpotMapper {
    ScenicSpot findById(Long id);
    List<ScenicSpot> findList(@Param("city") String city, @Param("district") String district,
                              @Param("minRating") Integer minRating, @Param("keyword") String keyword,
                              @Param("status") Integer status);
    int insert(ScenicSpot scenicSpot);
    int update(ScenicSpot scenicSpot);
    int delete(Long id);
    int updateRating(@Param("id") Long id, @Param("rating") java.math.BigDecimal rating, @Param("reviewCount") Integer reviewCount);
    int count();
    List<ScenicSpot> findTopRated(int limit);
    List<String> findAllCities();
    List<java.util.Map<String, Object>> countByCity();
    List<java.util.Map<String, Object>> topRatedWithName(@Param("limit") int limit);
}
