package com.office.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateNoticeDTO {
    
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;
    
    private String content;
    
    @Size(max = 50, message = "作者长度不能超过50个字符")
    private String author;
    
    private Integer type;
    
    private Integer status;
    
    private LocalDateTime publishTime;
    
    private LocalDateTime expireTime;
    
    private String linkUrl;
}
