package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.News;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface NewsMapper {
    News findById(Long id);
    List<News> findList(@Param("category") String category, @Param("status") Integer status, @Param("keyword") String keyword);
    int insert(News news);
    int update(News news);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int delete(Long id);
    int count();
}
