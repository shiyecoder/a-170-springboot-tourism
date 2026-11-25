package com.hebei.tourism.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Collection;
import com.hebei.tourism.mapper.CollectionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CollectionService {

    @Autowired
    private CollectionMapper collectionMapper;

    public Result<String> toggle(Long userId, String targetType, Long targetId) {
        int count = collectionMapper.isCollected(userId, targetType, targetId);
        if (count > 0) {
            collectionMapper.delete(userId, targetType, targetId);
            return Result.success("已取消收藏");
        } else {
            Collection collection = new Collection();
            collection.setUserId(userId);
            collection.setTargetType(targetType);
            collection.setTargetId(targetId);
            collectionMapper.insert(collection);
            return Result.success("收藏成功");
        }
    }

    public PageResult<Collection> list(Long userId, String targetType, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Collection> list = collectionMapper.findByUserId(userId, targetType);
        PageInfo<Collection> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    public boolean isCollected(Long userId, String targetType, Long targetId) {
        return collectionMapper.isCollected(userId, targetType, targetId) > 0;
    }
}
