package com.campus.lostfound.service;

import com.campus.lostfound.common.BusinessException;
import com.campus.lostfound.dto.AuthResponse;
import com.campus.lostfound.dto.ChangePasswordRequest;
import com.campus.lostfound.dto.LoginRequest;
import com.campus.lostfound.dto.ProfileUpdateRequest;
import com.campus.lostfound.dto.RegisterRequest;
import com.campus.lostfound.dto.UserDto;
import com.campus.lostfound.entity.Role;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.repository.UserRepository;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.security.CurrentUser;
import com.campus.lostfound.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw BusinessException.badRequest("该用户名已被注册，请更换一个");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setNickname(request.nickname().trim());
        user.setPhone(normalize(request.phone()));
        user.setRole(Role.USER);
        user.setEnabled(true);
        userRepository.save(user);
        return new AuthResponse(jwtUtil.generateToken(user), UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> BusinessException.unauthorized("用户名或密码错误"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw BusinessException.unauthorized("用户名或密码错误");
        }
        if (!user.isEnabled()) {
            throw BusinessException.forbidden("账号已被禁用，请联系管理员");
        }
        return new AuthResponse(jwtUtil.generateToken(user), UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public UserDto currentUser() {
        CurrentUser currentUser = AuthContext.requireUser();
        User user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> BusinessException.unauthorized("用户不存在或已失效"));
        return UserDto.from(user);
    }

    @Transactional
    public UserDto updateProfile(ProfileUpdateRequest request) {
        CurrentUser currentUser = AuthContext.requireUser();
        User user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> BusinessException.unauthorized("用户不存在或已失效"));
        user.setNickname(request.nickname().trim());
        user.setPhone(normalize(request.phone()));
        userRepository.save(user);
        return UserDto.from(user);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        CurrentUser currentUser = AuthContext.requireUser();
        User user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> BusinessException.unauthorized("用户不存在或已失效"));
        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw BusinessException.badRequest("当前密码不正确");
        }
        if (request.oldPassword().equals(request.newPassword())) {
            throw BusinessException.badRequest("新密码不能与当前密码相同");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
