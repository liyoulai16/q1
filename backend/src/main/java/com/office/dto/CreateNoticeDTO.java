package com.office.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateNoticeDTO {
    
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;
    
    @NotBlank(message = "内容不能为空")
    private String content;
    
    @Size(max = 50, message = "作者长度不能超过50个字符")
    private String author;
    
    private Integer type;
    
    private Integer status;
    
    private LocalDateTime publishTime;
    
    private LocalDateTime expireTime;
    
    private String linkUrl;
}
