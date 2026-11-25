package com.hebei.tourism.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.News;
import com.hebei.tourism.mapper.CollectionMapper;
import com.hebei.tourism.mapper.NewsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NewsService {

    @Autowired
    private NewsMapper newsMapper;
    @Autowired
    private CollectionMapper collectionMapper;

    public PageResult<News> list(String category, Integer status, String keyword, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<News> list = newsMapper.findList(category, status, keyword);
        PageInfo<News> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    public Result<News> detail(Long id, Long userId) {
        News news = newsMapper.findById(id);
        if (news == null) return Result.error("资讯不存在");
        if (userId != null) {
            news.setCollected(collectionMapper.isCollected(userId, "NEWS", id) > 0);
        }
        return Result.success(news);
    }

    public Result<String> add(News news) {
        if (news.getStatus() == null) news.setStatus(1);
        newsMapper.insert(news);
        return Result.success("发布成功");
    }

    public Result<String> update(News news) {
        newsMapper.update(news);
        return Result.success("更新成功");
    }

    public Result<String> updateStatus(Long id, Integer status) {
        newsMapper.updateStatus(id, status);
        return Result.success(status == 1 ? "已上架" : "已下架");
    }

    public Result<String> delete(Long id) {
        newsMapper.delete(id);
        return Result.success("删除成功");
    }
}
