package com.hebei.tourism.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class Product {
    private Long id;
    private Long merchantId;
    private Long scenicSpotId;
    private String name;
    private String type;
    private BigDecimal price;
    private Integer stock;
    private String spec;
    private String rules;
    private String coverImage;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 非数据库字段 */
    private transient String merchantName;
    private transient String scenicSpotName;
}
