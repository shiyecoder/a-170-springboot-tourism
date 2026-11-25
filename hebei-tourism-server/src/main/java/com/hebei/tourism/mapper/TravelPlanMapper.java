package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.TravelPlan;
import com.hebei.tourism.entity.TravelPlanItem;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface TravelPlanMapper {
    TravelPlan findById(Long id);
    List<TravelPlan> findByUserId(Long userId);
    int insert(TravelPlan plan);
    int update(TravelPlan plan);
    int delete(Long id);

    List<TravelPlanItem> findItemsByPlanId(Long planId);
    int insertItem(TravelPlanItem item);
    int deleteItemsByPlanId(Long planId);
}
