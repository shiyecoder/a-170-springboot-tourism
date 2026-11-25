package com.hebei.tourism.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class TravelPlanItem {
    private Long id;
    private Long planId;
    private String targetType;
    private Long targetId;
    private String targetName;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date visitDate;
    private Integer duration;
    private Integer sortOrder;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
