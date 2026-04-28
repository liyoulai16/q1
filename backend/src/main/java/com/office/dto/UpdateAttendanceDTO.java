package com.office.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class UpdateAttendanceDTO {
    
    private Long userId;
    
    private LocalDate date;
    
    private LocalTime checkInTime;
    
    private LocalTime checkOutTime;
    
    private Integer status;
    
    private String location;
    
    private String remark;
}
