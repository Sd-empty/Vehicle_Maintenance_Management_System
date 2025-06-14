package com.vehicle.maintenance.service;

import com.vehicle.maintenance.dto.JwtResponse;
import com.vehicle.maintenance.dto.LoginRequest;
import com.vehicle.maintenance.dto.RegisterRequest;
import com.vehicle.maintenance.entity.User;
import com.vehicle.maintenance.entity.enums.UserRole;
import com.vehicle.maintenance.repository.UserRepository;
import com.vehicle.maintenance.security.JwtUtil;
import com.vehicle.maintenance.security.UserPrincipal;
import com.vehicle.maintenance.utils.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务
 */
@Slf4j
@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录
     */
    public JwtResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtil.generateJwtToken(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        return new JwtResponse(jwt,
                userPrincipal.getId(),
                userPrincipal.getUsername(),
                userPrincipal.getRealName(),
                userPrincipal.getAuthorities().iterator().next().getAuthority());
    }

    /**
     * 用户注册
     */
    @Transactional
    public JwtResponse register(RegisterRequest registerRequest) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BusinessException("用户名已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRealName(registerRequest.getRealName());
        user.setPhone(registerRequest.getPhone());
        user.setEmail(registerRequest.getEmail());
        user.setRole(registerRequest.getRole());

        User savedUser = userRepository.save(user);
        
        log.info("新用户注册成功: {}", savedUser.getUsername());
        
        // 自动登录并返回JWT响应
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(registerRequest.getUsername());
        loginRequest.setPassword(registerRequest.getPassword());
        
        return login(loginRequest);
    }

    /**
     * 获取当前登录用户
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            return userRepository.findById(userPrincipal.getId())
                    .orElseThrow(() -> new BusinessException("当前用户不存在"));
        }
        throw new BusinessException("用户未登录");
    }

    /**
     * 刷新Token
     */
    public JwtResponse refreshToken(String token) {
        try {
            // 移除 Bearer 前缀
            String jwt = token.replace("Bearer ", "");
            
            if (jwtUtil.validateJwtToken(jwt)) {
                String username = jwtUtil.getUsernameFromJwtToken(jwt);
                User user = userRepository.findByUsername(username)
                        .orElseThrow(() -> new BusinessException("用户不存在"));
                
                // 创建新的认证对象
                UserPrincipal userPrincipal = UserPrincipal.create(user);
                Authentication authentication = new UsernamePasswordAuthenticationToken(
                        userPrincipal, null, userPrincipal.getAuthorities());
                
                // 生成新Token
                String newJwt = jwtUtil.generateJwtToken(authentication);
                
                return new JwtResponse(newJwt,
                        user.getId(),
                        user.getUsername(),
                        user.getRealName(),
                        user.getRole().name());
            } else {
                throw new BusinessException("Token无效");
            }
        } catch (Exception e) {
            throw new BusinessException("Token刷新失败: " + e.getMessage());
        }
    }

    /**
     * 验证Token
     */
    public boolean validateToken(String token) {
        try {
            // 移除 Bearer 前缀
            String jwt = token.replace("Bearer ", "");
            return jwtUtil.validateJwtToken(jwt);
        } catch (Exception e) {
            return false;
        }
    }
} 
