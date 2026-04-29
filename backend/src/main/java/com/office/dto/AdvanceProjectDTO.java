package com.office.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdvanceProjectDTO {
    
    @NotNull(message = "项目ID不能为空")
    private Long projectId;
    
    private Integer newStatus;
    
    private Integer progress;
    
    private String remark;
}
