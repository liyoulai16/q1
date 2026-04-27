package com.office.controller;

import com.office.common.Result;
import com.office.dto.ChangePasswordDTO;
import com.office.dto.LoginResponseDTO;
import com.office.dto.UpdateUserInfoDTO;
import com.office.entity.User;
import com.office.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public Result<LoginResponseDTO.UserInfoDTO> getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未登录");
        }
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        if (user == null) {
            return Result.error(401, "用户不存在");
        }
        LoginResponseDTO.UserInfoDTO userInfo = new LoginResponseDTO.UserInfoDTO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setNickname(user.getNickname());
        userInfo.setEmail(user.getEmail());
        userInfo.setPhone(user.getPhone());
        userInfo.setAvatar(user.getAvatar());
        return Result.success(userInfo);
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateUserInfoDTO updateUserInfoDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未登录");
        }
        String username = authentication.getName();
        userService.updateUserInfo(username, updateUserInfoDTO);
        return Result.success();
    }

    @PostMapping("/change-password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO changePasswordDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未登录");
        }
        String username = authentication.getName();
        userService.changePassword(username, changePasswordDTO);
        return Result.success();
    }

    @GetMapping("/check-email-exclude-self")
    public Result<Boolean> checkEmailExcludeSelf(@RequestParam String email) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未登录");
        }
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        if (user == null) {
            return Result.error(401, "用户不存在");
        }
        
        if (email.equals(user.getEmail())) {
            return Result.success(false);
        }
        
        boolean exists = userService.existsByEmail(email);
        return Result.success(exists);
    }

    @GetMapping("/check-phone-exclude-self")
    public Result<Boolean> checkPhoneExcludeSelf(@RequestParam String phone) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未登录");
        }
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        if (user == null) {
            return Result.error(401, "用户不存在");
        }
        
        if (phone.equals(user.getPhone())) {
            return Result.success(false);
        }
        
        boolean exists = userService.existsByPhone(phone);
        return Result.success(exists);
    }
}
