package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.ScenicSpot;
import com.hebei.tourism.service.ScenicSpotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/scenic")
public class ScenicSpotController {

    @Autowired
    private ScenicSpotService scenicSpotService;

    @GetMapping("/list")
    public Result<PageResult<ScenicSpot>> list(@RequestParam(required = false) String city,
                                                @RequestParam(required = false) String district,
                                                @RequestParam(required = false) Integer minRating,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Integer status,
                                                @RequestParam(defaultValue = "1") int pageNum,
                                                @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(scenicSpotService.list(city, district, minRating, keyword, status, pageNum, pageSize));
    }

    @GetMapping("/detail/{id}")
    public Result<ScenicSpot> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = null;
        try { userId = (Long) request.getAttribute("userId"); } catch (Exception e) {}
        return scenicSpotService.detail(id, userId);
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody ScenicSpot scenicSpot) {
        return scenicSpotService.add(scenicSpot);
    }

    @PutMapping("/update")
    public Result<String> update(@RequestBody ScenicSpot scenicSpot) {
        return scenicSpotService.update(scenicSpot);
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        return scenicSpotService.delete(id);
    }

    @PutMapping("/status/{id}")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return scenicSpotService.updateStatus(id, status);
    }

    @GetMapping("/topRated")
    public Result<List<ScenicSpot>> topRated(@RequestParam(defaultValue = "6") int limit) {
        return Result.success(scenicSpotService.topRated(limit));
    }

    @GetMapping("/cities")
    public Result<List<String>> cities() {
        return Result.success(scenicSpotService.allCities());
    }
}
