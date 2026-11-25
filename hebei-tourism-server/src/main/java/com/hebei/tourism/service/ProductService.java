package com.hebei.tourism.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Product;
import com.hebei.tourism.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    public PageResult<Product> list(Long merchantId, String type, Integer status, String keyword, Long scenicSpotId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.findList(merchantId, type, status, keyword, scenicSpotId);
        PageInfo<Product> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    public Result<Product> detail(Long id) {
        Product product = productMapper.findById(id);
        if (product == null) return Result.error("产品不存在");
        return Result.success(product);
    }

    public Result<String> add(Product product) {
        if (product.getStatus() == null) product.setStatus(1);
        productMapper.insert(product);
        return Result.success("添加成功");
    }

    public Result<String> update(Product product) {
        productMapper.update(product);
        return Result.success("更新成功");
    }

    public Result<String> updateStatus(Long id, Integer status) {
        productMapper.updateStatus(id, status);
        return Result.success(status == 1 ? "已上架" : "已下架");
    }

    public Result<String> batchUpdateStatus(List<Long> ids, Integer status) {
        productMapper.batchUpdateStatus(ids, status);
        return Result.success("批量操作成功");
    }
}
