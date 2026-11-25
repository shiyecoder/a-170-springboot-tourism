package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.AuditRecord;
import com.hebei.tourism.service.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/audit")
public class AuditController {

    @Autowired
    private AuditService auditService;

    @GetMapping("/list")
    public Result<PageResult<AuditRecord>> list(@RequestParam(required = false) String auditType,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(defaultValue = "1") int pageNum,
                                                  @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(auditService.list(auditType, status, keyword, pageNum, pageSize));
    }

    @GetMapping("/detail/{id}")
    public Result<AuditRecord> detail(@PathVariable Long id) {
        return auditService.detail(id);
    }

    @PutMapping("/handle/{id}")
    public Result<String> handle(@PathVariable Long id, @RequestBody Map<String, String> params, HttpServletRequest request) {
        Long reviewerId = (Long) request.getAttribute("userId");
        return auditService.audit(id, params.get("status"), params.get("rejectReason"), reviewerId);
    }
}
