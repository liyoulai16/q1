package com.office.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class AttendanceQueryDTO {
    
    private Long userId;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private Integer status;
    
    private Long pageNum = 1L;
    
    private Long pageSize = 10L;
}
