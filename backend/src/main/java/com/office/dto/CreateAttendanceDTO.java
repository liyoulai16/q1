package com.office.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateAttendanceDTO {
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "考勤日期不能为空")
    private LocalDate date;
    
    private LocalTime checkInTime;
    
    private LocalTime checkOutTime;
    
    private Integer status;
    
    private String location;
    
    private String remark;
}
