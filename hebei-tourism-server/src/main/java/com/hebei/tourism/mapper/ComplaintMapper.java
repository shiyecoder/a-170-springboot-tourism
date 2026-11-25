package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.Complaint;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface ComplaintMapper {
    Complaint findById(Long id);
    Complaint findByComplaintNo(String complaintNo);
    List<Complaint> findList(@Param("userId") Long userId, @Param("status") String status, @Param("keyword") String keyword);
    int insert(Complaint complaint);
    int update(Complaint complaint);
    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("result") String result, @Param("handlerId") Long handlerId);
    int count();
    int countByStatus(String status);
    List<Map<String, Object>> countByType();
}
