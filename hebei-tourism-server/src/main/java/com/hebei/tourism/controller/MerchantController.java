package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.MerchantInfo;
import com.hebei.tourism.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/merchant")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @GetMapping("/info")
    public Result<MerchantInfo> getInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return merchantService.getInfo(userId);
    }

    @GetMapping("/detail/{id}")
    public Result<MerchantInfo> detail(@PathVariable Long id) {
        return merchantService.getById(id);
    }

    @PutMapping("/update")
    public Result<String> updateInfo(@RequestBody MerchantInfo info) {
        return merchantService.updateInfo(info);
    }

    @GetMapping("/list")
    public Result<PageResult<MerchantInfo>> list(@RequestParam(required = false) String businessType,
                                                  @RequestParam(required = false) String auditStatus,
                                                  @RequestParam(required = false) String city,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(defaultValue = "1") int pageNum,
                                                  @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(merchantService.list(businessType, auditStatus, city, keyword, pageNum, pageSize));
    }

    @PutMapping("/audit/{id}")
    public Result<String> audit(@PathVariable Long id, @RequestBody Map<String, String> params, HttpServletRequest request) {
        Long reviewerId = (Long) request.getAttribute("userId");
        return merchantService.audit(id, params.get("auditStatus"), params.get("rejectReason"), reviewerId);
    }
}
