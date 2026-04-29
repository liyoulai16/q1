package com.office.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreateTaskDTO {
    
    @NotBlank(message = "任务标题不能为空")
    @Size(max = 200, message = "任务标题长度不能超过200个字符")
    private String title;
    
    private String description;
    
    private Integer priority = 2;
    
    private Integer status = 1;
    
    private Integer progress = 0;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Long parentId;
    
    private List<Long> memberIds;
    
    private Long responsibleUserId;
}
