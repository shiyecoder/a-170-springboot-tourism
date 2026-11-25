package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.Product;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ProductMapper {
    Product findById(Long id);
    List<Product> findList(@Param("merchantId") Long merchantId, @Param("type") String type,
                           @Param("status") Integer status, @Param("keyword") String keyword,
                           @Param("scenicSpotId") Long scenicSpotId);
    int insert(Product product);
    int update(Product product);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int updateStock(@Param("id") Long id, @Param("stock") Integer stock);
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);
}
