package com.hebei.tourism.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class News {
    private Long id;
    private String title;
    private String category;
    private String content;
    private String coverImage;
    private String summary;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 非数据库字段 */
    private transient Boolean collected;
}
