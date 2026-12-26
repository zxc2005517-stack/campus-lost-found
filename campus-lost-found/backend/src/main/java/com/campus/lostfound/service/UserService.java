package com.campus.lostfound.service;

import com.campus.lostfound.common.BusinessException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dto.UserDto;
import com.campus.lostfound.entity.Role;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.repository.UserRepository;
import com.campus.lostfound.security.AuthContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public PageResult<UserDto> list(String keyword, int page, int size) {
        Specification<User> spec = (root, query, cb) -> {
            if (!StringUtils.hasText(keyword)) {
                return cb.conjunction();
            }
            String like = "%" + keyword.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.<String>get("username")), like),
                    cb.like(cb.lower(root.<String>get("nickname")), like),
                    cb.like(cb.lower(root.<String>get("phone")), like));
        };
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(safePage - 1, safeSize, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<User> users = userRepository.findAll(spec, pageable);
        List<UserDto> content = new ArrayList<>();
        users.getContent().forEach(user -> content.add(UserDto.from(user)));
        return PageResult.of(content, users.getTotalElements(), safePage, safeSize);
    }

    @Transactional
    public UserDto updateStatus(Long id, boolean enabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));
        Long currentId = AuthContext.requireUser().id();
        if (user.getId().equals(currentId)) {
            throw BusinessException.badRequest("不能修改自己的账号状态");
        }
        if (user.getRole() == Role.ADMIN) {
            throw BusinessException.badRequest("不能修改管理员账号的状态");
        }
        user.setEnabled(enabled);
        userRepository.save(user);
        return UserDto.from(user);
    }

    @Transactional
    public void resetPassword(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));
        if (user.getRole() == Role.ADMIN) {
            throw BusinessException.badRequest("不能在此重置管理员密码");
        }
        user.setPassword(passwordEncoder.encode("123456"));
        userRepository.save(user);
    }
}
