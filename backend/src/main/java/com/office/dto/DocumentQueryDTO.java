package com.office.dto;

import lombok.Data;

@Data
public class DocumentQueryDTO {
    
    private String title;
    
    private String author;
    
    private Integer type;
    
    private Integer status;
    
    private String fileType;
    
    private Long pageNum = 1L;
    
    private Long pageSize = 10L;
}
