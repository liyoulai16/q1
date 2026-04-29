package com.office.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateProjectDTO {
    
    @Size(max = 200, message = "项目名称长度不能超过200个字符")
    private String name;
    
    private String description;
    
    private String logo;
    
    private Integer status;
    
    private Integer progress;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
}
