package com.hebei.tourism.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.ScenicSpot;
import com.hebei.tourism.mapper.CollectionMapper;
import com.hebei.tourism.mapper.ScenicSpotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScenicSpotService {

    @Autowired
    private ScenicSpotMapper scenicSpotMapper;
    @Autowired
    private CollectionMapper collectionMapper;

    public PageResult<ScenicSpot> list(String city, String district, Integer minRating, String keyword, Integer status, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ScenicSpot> list = scenicSpotMapper.findList(city, district, minRating, keyword, status);
        PageInfo<ScenicSpot> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    public Result<ScenicSpot> detail(Long id, Long userId) {
        ScenicSpot spot = scenicSpotMapper.findById(id);
        if (spot == null) return Result.error("景点不存在");

        // 检查是否已收藏
        if (userId != null) {
            int collected = collectionMapper.isCollected(userId, "SCENIC", id);
            spot.setCollected(collected > 0);
        }
        return Result.success(spot);
    }

    public Result<String> add(ScenicSpot scenicSpot) {
        if (scenicSpot.getStatus() == null) scenicSpot.setStatus(1);
        if (scenicSpot.getRating() == null) scenicSpot.setRating(java.math.BigDecimal.ZERO);
        if (scenicSpot.getReviewCount() == null) scenicSpot.setReviewCount(0);
        scenicSpotMapper.insert(scenicSpot);
        return Result.success("添加成功");
    }

    public Result<String> update(ScenicSpot scenicSpot) {
        scenicSpotMapper.update(scenicSpot);
        return Result.success("更新成功");
    }

    public Result<String> delete(Long id) {
        scenicSpotMapper.delete(id);
        return Result.success("删除成功");
    }

    public Result<String> updateStatus(Long id, Integer status) {
        ScenicSpot spot = new ScenicSpot();
        spot.setId(id);
        spot.setStatus(status);
        scenicSpotMapper.update(spot);
        return Result.success(status == 1 ? "已上架" : "已下架");
    }

    public List<ScenicSpot> topRated(int limit) {
        return scenicSpotMapper.findTopRated(limit);
    }

    public List<String> allCities() {
        return scenicSpotMapper.findAllCities();
    }
}
