package com.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NoteDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    private String content;
    private String category;
    private String tags;
}
