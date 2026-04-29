package com.office.dto;

import lombok.Data;

import java.util.List;

@Data
public class AddProjectMemberDTO {
    
    private Long projectId;
    
    private List<Long> userIds;
    
    private Integer role = 2;
}
