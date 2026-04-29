package com.office.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskQueryDTO {
    
    private String title;
    
    private Long creatorId;
    
    private Long userId;
    
    private Long projectId;
    
    private Integer priority;
    
    private Integer status;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Long pageNum = 1L;
    
    private Long pageSize = 10L;
}
