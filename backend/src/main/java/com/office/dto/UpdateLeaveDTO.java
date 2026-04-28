package com.office.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateLeaveDTO {
    
    private Integer type;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private String reason;
}
