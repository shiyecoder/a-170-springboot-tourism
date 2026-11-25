package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.Collection;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface CollectionMapper {
    List<Collection> findByUserId(@Param("userId") Long userId, @Param("targetType") String targetType);
    int insert(Collection collection);
    int delete(@Param("userId") Long userId, @Param("targetType") String targetType, @Param("targetId") Long targetId);
    int isCollected(@Param("userId") Long userId, @Param("targetType") String targetType, @Param("targetId") Long targetId);
}
