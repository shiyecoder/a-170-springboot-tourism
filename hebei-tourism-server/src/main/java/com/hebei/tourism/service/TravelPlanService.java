package com.hebei.tourism.service;

import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.TravelPlan;
import com.hebei.tourism.entity.TravelPlanItem;
import com.hebei.tourism.mapper.TravelPlanMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TravelPlanService {

    @Autowired
    private TravelPlanMapper travelPlanMapper;

    public List<TravelPlan> listByUser(Long userId) {
        List<TravelPlan> plans = travelPlanMapper.findByUserId(userId);
        for (TravelPlan plan : plans) {
            plan.setItems(travelPlanMapper.findItemsByPlanId(plan.getId()));
        }
        return plans;
    }

    public Result<TravelPlan> detail(Long id) {
        TravelPlan plan = travelPlanMapper.findById(id);
        if (plan == null) return Result.error("行程不存在");
        plan.setItems(travelPlanMapper.findItemsByPlanId(id));
        return Result.success(plan);
    }

    @Transactional
    public Result<TravelPlan> save(TravelPlan plan) {
        if (plan.getId() == null) {
            if (plan.getStatus() == null) plan.setStatus("DRAFT");
            travelPlanMapper.insert(plan);
        } else {
            travelPlanMapper.update(plan);
            travelPlanMapper.deleteItemsByPlanId(plan.getId());
        }

        if (plan.getItems() != null) {
            for (int i = 0; i < plan.getItems().size(); i++) {
                TravelPlanItem item = plan.getItems().get(i);
                item.setPlanId(plan.getId());
                item.setSortOrder(i + 1);
                travelPlanMapper.insertItem(item);
            }
        }

        plan.setItems(travelPlanMapper.findItemsByPlanId(plan.getId()));
        return Result.success("保存成功", plan);
    }

    public Result<String> delete(Long id) {
        travelPlanMapper.deleteItemsByPlanId(id);
        travelPlanMapper.delete(id);
        return Result.success("删除成功");
    }
}
