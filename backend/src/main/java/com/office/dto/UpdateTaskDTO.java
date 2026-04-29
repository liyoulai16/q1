package com.office.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateTaskDTO {
    
    @Size(max = 200, message = "任务标题长度不能超过200个字符")
    private String title;
    
    private String description;
    
    private Long projectId;
    
    private Integer priority;
    
    private Integer status;
    
    private Integer progress;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Long parentId;
}
