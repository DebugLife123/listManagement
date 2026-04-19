package com.schedule.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PomodoroDTO {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;
    private String taskName;
    private Integer completed;
}
