package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.CreateUserDTO;
import com.office.dto.DeleteUsersDTO;
import com.office.dto.UpdateUserDTO;
import com.office.dto.UserQueryDTO;
import com.office.entity.User;
import com.office.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户管理", description = "用户管理相关接口")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @Operation(summary = "分页查询用户列表")
    @GetMapping
    public Result<Page<User>> queryUsers(@Valid UserQueryDTO queryDTO) {
        Page<User> page = userService.queryUsers(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取用户详情")
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    @Operation(summary = "创建用户")
    @PostMapping
    public Result<Void> createUser(@Valid @RequestBody CreateUserDTO createUserDTO) {
        userService.createUser(createUserDTO);
        return Result.success();
    }

    @Operation(summary = "更新用户信息")
    @PutMapping("/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserDTO updateUserDTO) {
        userService.updateUser(id, updateUserDTO);
        return Result.success();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @Operation(summary = "批量删除用户")
    @PostMapping("/delete")
    public Result<Void> deleteUsers(@Valid @RequestBody DeleteUsersDTO deleteUsersDTO) {
        userService.deleteUsers(deleteUsersDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "重置用户密码")
    @PostMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        userService.resetPassword(id, newPassword);
        return Result.success();
    }

    @Operation(summary = "检查用户名是否存在")
    @GetMapping("/check-username")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        return Result.success(exists);
    }

    @Operation(summary = "检查邮箱是否存在（排除指定用户）")
    @GetMapping("/check-email")
    public Result<Boolean> checkEmail(@RequestParam String email, @RequestParam(required = false) Long excludeId) {
        boolean exists;
        if (excludeId != null) {
            User user = userService.getUserById(excludeId);
            if (email.equals(user.getEmail())) {
                return Result.success(false);
            }
        }
        exists = userService.existsByEmail(email);
        return Result.success(exists);
    }

    @Operation(summary = "检查手机号是否存在（排除指定用户）")
    @GetMapping("/check-phone")
    public Result<Boolean> checkPhone(@RequestParam String phone, @RequestParam(required = false) Long excludeId) {
        boolean exists;
        if (excludeId != null) {
            User user = userService.getUserById(excludeId);
            if (phone.equals(user.getPhone())) {
                return Result.success(false);
            }
        }
        exists = userService.existsByPhone(phone);
        return Result.success(exists);
    }
}
