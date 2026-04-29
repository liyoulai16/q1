package com.office.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreateProjectDTO {
    
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 200, message = "项目名称长度不能超过200个字符")
    private String name;
    
    private String description;
    
    private String logo;
    
    private Integer status = 1;
    
    private Integer progress = 0;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private List<Long> memberIds;
    
    private Long responsibleUserId;
}
