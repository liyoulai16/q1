package com.office.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.dto.ChangePasswordDTO;
import com.office.dto.LoginDTO;
import com.office.dto.LoginResponseDTO;
import com.office.dto.RegisterDTO;
import com.office.dto.UpdateUserInfoDTO;
import com.office.entity.User;
import com.office.exception.BusinessException;
import com.office.mapper.UserMapper;
import com.office.security.JwtTokenService;
import com.office.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> 
        implements UserService, UserDetailsService {

    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    
    @Value("${jwt.expiration}")
    private Long expiration;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = getByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        if (user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }

    @Override
    public LoginResponseDTO login(LoginDTO loginDTO) {
        User user = getByUsername(loginDTO.getUsername());
        
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        if (user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }
        
        UserDetails userDetails = loadUserByUsername(user.getUsername());
        String token = jwtTokenService.generateToken(userDetails);
        
        LoginResponseDTO response = new LoginResponseDTO();
        response.setToken(token);
        response.setTokenType("Bearer");
        response.setExpiresIn(expiration / 1000);
        
        LoginResponseDTO.UserInfoDTO userInfo = new LoginResponseDTO.UserInfoDTO();
        BeanUtils.copyProperties(user, userInfo);
        response.setUser(userInfo);
        
        log.info("用户 {} 登录成功", user.getUsername());
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO) {
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        
        if (existsByUsername(registerDTO.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        if (registerDTO.getEmail() != null && !registerDTO.getEmail().isEmpty() 
                && existsByEmail(registerDTO.getEmail())) {
            throw new BusinessException("邮箱已被注册");
        }
        
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname());
        user.setEmail(registerDTO.getEmail());
        user.setPhone(registerDTO.getPhone());
        user.setStatus(1);
        user.setDeleted(0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        save(user);
        log.info("用户 {} 注册成功", user.getUsername());
    }

    @Override
    public User getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getDeleted, 0));
    }

    @Override
    public boolean existsByUsername(String username) {
        return count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getDeleted, 0)) > 0;
    }

    @Override
    public boolean existsByEmail(String email) {
        return count(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, email)
                .eq(User::getDeleted, 0)) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(String username, UpdateUserInfoDTO updateUserInfoDTO) {
        User user = getByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (StringUtils.hasText(updateUserInfoDTO.getEmail()) 
                && !updateUserInfoDTO.getEmail().equals(user.getEmail())) {
            if (existsByEmail(updateUserInfoDTO.getEmail())) {
                throw new BusinessException("邮箱已被其他用户使用");
            }
        }

        if (StringUtils.hasText(updateUserInfoDTO.getPhone()) 
                && !updateUserInfoDTO.getPhone().equals(user.getPhone())) {
            if (existsByPhone(updateUserInfoDTO.getPhone())) {
                throw new BusinessException("手机号已被其他用户使用");
            }
        }

        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, user.getId());

        if (updateUserInfoDTO.getNickname() != null) {
            updateWrapper.set(User::getNickname, updateUserInfoDTO.getNickname());
        }
        if (updateUserInfoDTO.getEmail() != null) {
            updateWrapper.set(User::getEmail, updateUserInfoDTO.getEmail());
        }
        if (updateUserInfoDTO.getPhone() != null) {
            updateWrapper.set(User::getPhone, updateUserInfoDTO.getPhone());
        }
        if (updateUserInfoDTO.getAvatar() != null) {
            updateWrapper.set(User::getAvatar, updateUserInfoDTO.getAvatar());
        }
        updateWrapper.set(User::getUpdateTime, LocalDateTime.now());

        update(updateWrapper);
        log.info("用户 {} 更新个人信息成功", username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(String username, ChangePasswordDTO changePasswordDTO) {
        if (!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的新密码不一致");
        }

        User user = getByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!passwordEncoder.matches(changePasswordDTO.getOldPassword(), user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, user.getId())
                .set(User::getPassword, passwordEncoder.encode(changePasswordDTO.getNewPassword()))
                .set(User::getUpdateTime, LocalDateTime.now());

        update(updateWrapper);
        log.info("用户 {} 修改密码成功", username);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return count(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, phone)
                .eq(User::getDeleted, 0)) > 0;
    }
}
