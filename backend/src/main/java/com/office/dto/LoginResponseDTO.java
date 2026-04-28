package com.office.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class LoginResponseDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String token;
    private String tokenType;
    private Long expiresIn;
    private UserInfoDTO user;

    @Data
    public static class UserInfoDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private Long id;
        private String username;
        private String nickname;
        private String email;
        private String phone;
        private String avatar;
        private Integer role;
    }
}
