package com.hebei.tourism.controller;

import com.hebei.tourism.common.Result;
import com.hebei.tourism.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/admin")
    public Result<Map<String, Object>> adminDashboard() {
        return Result.success(dashboardService.adminDashboard());
    }

    @GetMapping("/merchant")
    public Result<Map<String, Object>> merchantDashboard(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(dashboardService.merchantDashboard(userId));
    }
}
