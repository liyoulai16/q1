package com.office.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class DeleteUsersDTO {
    
    @NotNull(message = "用户ID列表不能为空")
    private List<Long> ids;
}
