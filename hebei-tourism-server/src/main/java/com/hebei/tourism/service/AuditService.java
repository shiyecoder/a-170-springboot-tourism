package com.hebei.tourism.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.AuditRecord;
import com.hebei.tourism.mapper.AuditRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {

    @Autowired
    private AuditRecordMapper auditRecordMapper;

    public PageResult<AuditRecord> list(String auditType, String status, String keyword, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<AuditRecord> list = auditRecordMapper.findList(auditType, status, keyword);
        PageInfo<AuditRecord> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    public Result<AuditRecord> detail(Long id) {
        AuditRecord record = auditRecordMapper.findById(id);
        if (record == null) return Result.error("审核记录不存在");
        return Result.success(record);
    }

    public Result<String> audit(Long id, String status, String rejectReason, Long reviewerId) {
        auditRecordMapper.updateStatus(id, status, rejectReason, reviewerId);
        return Result.success("审核完成");
    }
}
