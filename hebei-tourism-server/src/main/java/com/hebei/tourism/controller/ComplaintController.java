package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Complaint;
import com.hebei.tourism.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/complaint")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    @PostMapping("/submit")
    public Result<String> submit(@RequestBody Complaint complaint, HttpServletRequest request) {
        complaint.setUserId((Long) request.getAttribute("userId"));
        return complaintService.submit(complaint);
    }

    @PutMapping("/handle/{id}")
    public Result<String> handle(@PathVariable Long id, @RequestBody Map<String, String> params, HttpServletRequest request) {
        Long handlerId = (Long) request.getAttribute("userId");
        return complaintService.handle(id, params.get("status"), params.get("result"), handlerId);
    }

    @PutMapping("/withdraw/{id}")
    public Result<String> withdraw(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return complaintService.withdraw(id, userId);
    }

    @GetMapping("/list")
    public Result<PageResult<Complaint>> list(@RequestParam(required = false) Long userId,
                                               @RequestParam(required = false) String status,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(complaintService.list(userId, status, keyword, pageNum, pageSize));
    }

    @GetMapping("/my")
    public Result<PageResult<Complaint>> myComplaints(@RequestParam(required = false) String status,
                                                       @RequestParam(defaultValue = "1") int pageNum,
                                                       @RequestParam(defaultValue = "10") int pageSize,
                                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(complaintService.list(userId, status, null, pageNum, pageSize));
    }

    @GetMapping("/detail/{id}")
    public Result<Complaint> detail(@PathVariable Long id) {
        return complaintService.detail(id);
    }
}
