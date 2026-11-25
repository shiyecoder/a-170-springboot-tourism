package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.MerchantInfo;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface MerchantInfoMapper {
    MerchantInfo findById(Long id);
    MerchantInfo findByUserId(Long userId);
    List<MerchantInfo> findList(@Param("businessType") String businessType, @Param("auditStatus") String auditStatus,
                                @Param("city") String city, @Param("keyword") String keyword);
    int insert(MerchantInfo merchantInfo);
    int update(MerchantInfo merchantInfo);
    int updateAuditStatus(@Param("id") Long id, @Param("auditStatus") String auditStatus, @Param("rejectReason") String rejectReason);
    int count();
    int countByAuditStatus(String auditStatus);
    List<java.util.Map<String, Object>> countByBusinessType();
}
