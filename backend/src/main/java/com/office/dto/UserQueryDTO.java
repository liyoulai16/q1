package com.office.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UserQueryDTO {
    
    private String username;
    
    private String nickname;
    
    private String email;
    
    private String phone;
    
    private Integer status;
    
    private Long pageNum = 1L;
    
    private Long pageSize = 10L;
}
