package com.hebei.tourism.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class AuditRecord {
    private Long id;
    private Long merchantId;
    private String auditType;
    private String content;
    private String status;
    private String rejectReason;
    private Long reviewerId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 非数据库字段 */
    private transient String merchantName;
    private transient String shopName;
    private transient String businessType;
}
