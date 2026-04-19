package com.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class TaskDTO {
    @NotBlank(message = "任务标题不能为空")
    private String title;
    private String description;
    private Integer priority;
    @NotNull(message = "任务日期不能为空")
    private LocalDate taskDate;
    private String startTime;
    private String endTime;
}
