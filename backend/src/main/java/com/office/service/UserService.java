package com.office.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.office.dto.ChangePasswordDTO;
import com.office.dto.LoginDTO;
import com.office.dto.LoginResponseDTO;
import com.office.dto.RegisterDTO;
import com.office.dto.UpdateUserInfoDTO;
import com.office.entity.User;

public interface UserService extends IService<User> {
    
    LoginResponseDTO login(LoginDTO loginDTO);
    
    void register(RegisterDTO registerDTO);
    
    User getByUsername(String username);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    void updateUserInfo(String username, UpdateUserInfoDTO updateUserInfoDTO);
    
    void changePassword(String username, ChangePasswordDTO changePasswordDTO);
    
    boolean existsByPhone(String phone);
}
