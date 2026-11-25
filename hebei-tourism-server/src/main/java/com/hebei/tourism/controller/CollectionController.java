package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Collection;
import com.hebei.tourism.service.CollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/collection")
public class CollectionController {

    @Autowired
    private CollectionService collectionService;

    @PostMapping("/toggle")
    public Result<String> toggle(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String targetType = (String) params.get("targetType");
        Long targetId = Long.valueOf(params.get("targetId").toString());
        return collectionService.toggle(userId, targetType, targetId);
    }

    @GetMapping("/list")
    public Result<PageResult<Collection>> list(@RequestParam(required = false) String targetType,
                                                @RequestParam(defaultValue = "1") int pageNum,
                                                @RequestParam(defaultValue = "10") int pageSize,
                                                HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(collectionService.list(userId, targetType, pageNum, pageSize));
    }

    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam String targetType, @RequestParam Long targetId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(collectionService.isCollected(userId, targetType, targetId));
    }
}
