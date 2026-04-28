package com.office.dto;

import lombok.Data;

@Data
public class LeaveQueryDTO {
    
    private Long userId;
    
    private Integer type;
    
    private Integer status;
    
    private String startDate;
    
    private String endDate;
    
    private Integer pageNum = 1;
    
    private Integer pageSize = 10;
}
