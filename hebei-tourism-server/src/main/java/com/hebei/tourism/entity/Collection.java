package com.hebei.tourism.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.ibatis.type.Alias;
import java.util.Date;

@Data
@Alias("UserCollection")
public class Collection {
    private Long id;
    private Long userId;
    private String targetType;
    private Long targetId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 非数据库字段 */
    private transient String targetName;
    private transient String targetImage;
    private transient String targetRating;
}
