package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Review;
import com.hebei.tourism.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping("/add")
    public Result<String> add(@RequestBody Review review, HttpServletRequest request) {
        review.setUserId((Long) request.getAttribute("userId"));
        return reviewService.add(review);
    }

    @PutMapping("/update")
    public Result<String> update(@RequestBody Review review) {
        return reviewService.update(review);
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        return reviewService.delete(id);
    }

    @PutMapping("/status/{id}")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return reviewService.updateStatus(id, status);
    }

    @GetMapping("/list")
    public Result<PageResult<Review>> list(@RequestParam(required = false) String targetType,
                                            @RequestParam(required = false) Long targetId,
                                            @RequestParam(required = false) Long merchantId,
                                            @RequestParam(required = false) Long userId,
                                            @RequestParam(required = false) Integer rating,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Integer status,
                                            @RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(reviewService.list(targetType, targetId, merchantId, userId, rating, keyword, status, pageNum, pageSize));
    }
}
