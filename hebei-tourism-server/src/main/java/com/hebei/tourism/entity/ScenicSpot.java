package com.hebei.tourism.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ScenicSpot {
    private Long id;
    private String name;
    private String description;
    private String openTime;
    private BigDecimal ticketPrice;
    private String location;
    private String city;
    private String district;
    private String level;
    private String coverImage;
    private String images;
    private String detail;
    private BigDecimal rating;
    private Integer reviewCount;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 非数据库字段 */
    private transient Boolean collected;
}
