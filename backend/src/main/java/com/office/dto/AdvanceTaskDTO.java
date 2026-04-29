package com.office.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdvanceTaskDTO {
    
    @NotNull(message = "任务ID不能为空")
    private Long taskId;
    
    private Integer newStatus;
    
    private Integer progress;
    
    private String remark;
}
