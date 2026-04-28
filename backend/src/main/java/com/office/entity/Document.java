package com.office.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_document")
public class Document implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private String description;
    
    private String author;
    
    private Integer type;
    
    private Integer status;
    
    private String filePath;
    
    private String fileType;
    
    private Long fileSize;
    
    private String fileUrl;
    
    private Integer downloadCount;
    
    private LocalDateTime publishTime;
    
    private LocalDateTime expireTime;
    
    private String keywords;
    
    @TableLogic
    private Integer deleted;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
