package com.hebei.tourism.controller;

import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.TravelPlan;
import com.hebei.tourism.service.TravelPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/plan")
public class TravelPlanController {

    @Autowired
    private TravelPlanService travelPlanService;

    @GetMapping("/list")
    public Result<List<TravelPlan>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(travelPlanService.listByUser(userId));
    }

    @GetMapping("/detail/{id}")
    public Result<TravelPlan> detail(@PathVariable Long id) {
        return travelPlanService.detail(id);
    }

    @PostMapping("/save")
    public Result<TravelPlan> save(@RequestBody TravelPlan plan, HttpServletRequest request) {
        plan.setUserId((Long) request.getAttribute("userId"));
        return travelPlanService.save(plan);
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        return travelPlanService.delete(id);
    }
}
