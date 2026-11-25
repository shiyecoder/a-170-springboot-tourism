package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.News;
import com.hebei.tourism.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/news")
public class NewsController {

    @Autowired
    private NewsService newsService;

    @GetMapping("/list")
    public Result<PageResult<News>> list(@RequestParam(required = false) String category,
                                          @RequestParam(required = false) Integer status,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(defaultValue = "1") int pageNum,
                                          @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(newsService.list(category, status, keyword, pageNum, pageSize));
    }

    @GetMapping("/detail/{id}")
    public Result<News> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = null;
        try { userId = (Long) request.getAttribute("userId"); } catch (Exception e) {}
        return newsService.detail(id, userId);
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody News news) {
        return newsService.add(news);
    }

    @PutMapping("/update")
    public Result<String> update(@RequestBody News news) {
        return newsService.update(news);
    }

    @PutMapping("/status/{id}")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return newsService.updateStatus(id, status);
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        return newsService.delete(id);
    }
}
