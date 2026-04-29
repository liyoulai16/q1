package com.office.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AddTaskMemberDTO {
    
    @NotNull(message = "任务ID不能为空")
    private Long taskId;
    
    @NotNull(message = "用户ID列表不能为空")
    private List<Long> userIds;
    
    private Integer role = 2;
}
