package com.schedule.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("website_bookmark")
public class WebsiteBookmark {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String url;
    private String description;
    private String icon;
    private String category;
    private Integer sortOrder;
    private Integer isPreset;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
