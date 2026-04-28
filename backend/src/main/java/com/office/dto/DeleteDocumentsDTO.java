package com.office.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class DeleteDocumentsDTO {
    
    @NotEmpty(message = "文档ID列表不能为空")
    private List<Long> ids;
}
