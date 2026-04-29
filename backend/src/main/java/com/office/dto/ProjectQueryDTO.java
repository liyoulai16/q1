package com.office.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProjectQueryDTO {
    
    private String name;
    
    private Long creatorId;
    
    private Long userId;
    
    private Integer status;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Long pageNum = 1L;
    
    private Long pageSize = 10L;
}
