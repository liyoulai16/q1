package com.office.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.dto.ChangePasswordDTO;
import com.office.dto.CreateUserDTO;
import com.office.dto.LoginDTO;
import com.office.dto.LoginResponseDTO;
import com.office.dto.RegisterDTO;
import com.office.dto.UpdateUserDTO;
import com.office.dto.UpdateUserInfoDTO;
import com.office.dto.UserQueryDTO;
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
import java.util.List;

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

    @Override
    public Page<User> queryUsers(UserQueryDTO queryDTO) {
        Page<User> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getDeleted, 0);
        
        if (StringUtils.hasText(queryDTO.getUsername())) {
            queryWrapper.like(User::getUsername, queryDTO.getUsername());
        }
        if (StringUtils.hasText(queryDTO.getNickname())) {
            queryWrapper.like(User::getNickname, queryDTO.getNickname());
        }
        if (StringUtils.hasText(queryDTO.getEmail())) {
            queryWrapper.like(User::getEmail, queryDTO.getEmail());
        }
        if (StringUtils.hasText(queryDTO.getPhone())) {
            queryWrapper.like(User::getPhone, queryDTO.getPhone());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(User::getStatus, queryDTO.getStatus());
        }
        
        queryWrapper.orderByDesc(User::getCreateTime);
        
        return page(page, queryWrapper);
    }

    @Override
    public User getUserById(Long id) {
        User user = getById(id);
        if (user == null || user.getDeleted() == 1) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(CreateUserDTO createUserDTO) {
        if (existsByUsername(createUserDTO.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        if (StringUtils.hasText(createUserDTO.getEmail()) 
                && existsByEmail(createUserDTO.getEmail())) {
            throw new BusinessException("邮箱已被注册");
        }
        
        if (StringUtils.hasText(createUserDTO.getPhone()) 
                && existsByPhone(createUserDTO.getPhone())) {
            throw new BusinessException("手机号已被注册");
        }
        
        User user = new User();
        BeanUtils.copyProperties(createUserDTO, user);
        user.setPassword(passwordEncoder.encode(createUserDTO.getPassword()));
        user.setDeleted(0);
        
        save(user);
        log.info("管理员创建用户 {} 成功", user.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, UpdateUserDTO updateUserDTO) {
        User user = getUserById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (StringUtils.hasText(updateUserDTO.getEmail()) 
                && !updateUserDTO.getEmail().equals(user.getEmail())) {
            if (existsByEmail(updateUserDTO.getEmail())) {
                throw new BusinessException("邮箱已被其他用户使用");
            }
        }

        if (StringUtils.hasText(updateUserDTO.getPhone()) 
                && !updateUserDTO.getPhone().equals(user.getPhone())) {
            if (existsByPhone(updateUserDTO.getPhone())) {
                throw new BusinessException("手机号已被其他用户使用");
            }
        }

        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, id);

        if (updateUserDTO.getNickname() != null) {
            updateWrapper.set(User::getNickname, updateUserDTO.getNickname());
        }
        if (updateUserDTO.getEmail() != null) {
            updateWrapper.set(User::getEmail, updateUserDTO.getEmail());
        }
        if (updateUserDTO.getPhone() != null) {
            updateWrapper.set(User::getPhone, updateUserDTO.getPhone());
        }
        if (updateUserDTO.getAvatar() != null) {
            updateWrapper.set(User::getAvatar, updateUserDTO.getAvatar());
        }
        if (updateUserDTO.getStatus() != null) {
            updateWrapper.set(User::getStatus, updateUserDTO.getStatus());
        }
        updateWrapper.set(User::getUpdateTime, LocalDateTime.now());

        update(updateWrapper);
        log.info("管理员更新用户 {} 成功", user.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        User user = getUserById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        removeById(id);
        log.info("管理员删除用户 {} 成功", user.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUsers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("用户ID列表不能为空");
        }
        
        removeByIds(ids);
        log.info("管理员批量删除用户 {} 成功", ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("密码长度至少为6位");
        }
        
        User user = getUserById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, id)
                .set(User::getPassword, passwordEncoder.encode(newPassword))
                .set(User::getUpdateTime, LocalDateTime.now());
        
        update(updateWrapper);
        log.info("管理员重置用户 {} 密码成功", user.getUsername());
    }
}
