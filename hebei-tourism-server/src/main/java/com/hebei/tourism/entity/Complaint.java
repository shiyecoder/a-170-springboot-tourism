package com.hebei.tourism.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class Complaint {
    private Long id;
    private Long userId;
    private String complaintNo;
    private String targetType;
    private Long targetId;
    private String complaintType;
    private String content;
    private String image;
    private String status;
    private String result;
    private Long handlerId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 非数据库字段 */
    private transient String userNickname;
    private transient String handlerName;
    private transient String targetName;
}
