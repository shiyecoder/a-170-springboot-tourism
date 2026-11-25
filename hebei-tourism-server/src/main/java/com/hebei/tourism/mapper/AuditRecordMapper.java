package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.AuditRecord;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface AuditRecordMapper {
    AuditRecord findById(Long id);
    List<AuditRecord> findList(@Param("auditType") String auditType, @Param("status") String status, @Param("keyword") String keyword);
    int insert(AuditRecord auditRecord);
    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("rejectReason") String rejectReason, @Param("reviewerId") Long reviewerId);
    int countByStatus(String status);
}
