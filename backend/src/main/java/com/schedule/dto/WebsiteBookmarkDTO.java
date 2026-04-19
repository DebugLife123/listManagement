package com.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WebsiteBookmarkDTO {
    @NotBlank(message = "网站名称不能为空")
    private String name;
    @NotBlank(message = "网站地址不能为空")
    private String url;
    private String description;
    private String icon;
    private String category;
    private Integer sortOrder;
}
