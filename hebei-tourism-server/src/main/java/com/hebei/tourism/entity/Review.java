package com.hebei.tourism.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class Review {
    private Long id;
    private Long userId;
    private Long orderId;
    private String targetType;
    private Long targetId;
    private Long merchantId;
    private Integer rating;
    private String content;
    private String image;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 非数据库字段 */
    private transient String userNickname;
    private transient String userAvatar;
    private transient String targetName;
}
