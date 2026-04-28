package com.office.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckInDTO {
    
    private String location;
    
    private String remark;
}
