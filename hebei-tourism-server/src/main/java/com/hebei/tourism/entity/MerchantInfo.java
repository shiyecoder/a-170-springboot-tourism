package com.hebei.tourism.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class MerchantInfo {
    private Long id;
    private Long userId;
    private String shopName;
    private String businessType;
    private String description;
    private String businessHours;
    private String contact;
    private String address;
    private String city;
    private String coverImage;
    private String auditStatus;
    private String rejectReason;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 非数据库字段 */
    private transient String username;
}
