package com.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CourseDTO {
    @NotBlank(message = "课程名称不能为空")
    private String courseName;
    private String teacher;
    private String location;
    @NotNull(message = "星期不能为空")
    private Integer dayOfWeek;
    @NotNull(message = "开始节次不能为空")
    private Integer startSection;
    @NotNull(message = "结束节次不能为空")
    private Integer endSection;
    private String color;
    private String semester;
    private Integer weekIndex;
}
