package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Product;
import com.hebei.tourism.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    public Result<PageResult<Product>> list(@RequestParam(required = false) Long merchantId,
                                             @RequestParam(required = false) String type,
                                             @RequestParam(required = false) Integer status,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Long scenicSpotId,
                                             @RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(productService.list(merchantId, type, status, keyword, scenicSpotId, pageNum, pageSize));
    }

    @GetMapping("/detail/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        return productService.detail(id);
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody Product product) {
        return productService.add(product);
    }

    @PutMapping("/update")
    public Result<String> update(@RequestBody Product product) {
        return productService.update(product);
    }

    @PutMapping("/status/{id}")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return productService.updateStatus(id, status);
    }

    @PutMapping("/batchStatus")
    public Result<String> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        List<Long> ids = (List<Long>) params.get("ids");
        Integer status = (Integer) params.get("status");
        return productService.batchUpdateStatus(ids, status);
    }
}
