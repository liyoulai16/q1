package com.office.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentAttendanceDTO {
    
    @NotBlank(message = "批注内容不能为空")
    @Size(max = 1000, message = "批注内容不能超过1000个字符")
    private String adminComment;
}
