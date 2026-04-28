package com.office.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApproveLeaveDTO {
    
    @NotNull(message = "审批状态不能为空")
    private Integer status;
    
    private String approveComment;
}
