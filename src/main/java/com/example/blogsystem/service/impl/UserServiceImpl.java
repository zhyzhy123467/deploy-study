package com.example.blogsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.blogsystem.dto.LoginRequest;
import com.example.blogsystem.dto.RegisterRequest;
import com.example.blogsystem.entity.User;
import com.example.blogsystem.exception.BusinessException;
import com.example.blogsystem.mapper.UserMapper;
import com.example.blogsystem.service.UserService;
import com.example.blogsystem.utils.JwtUtil;
import com.example.blogsystem.vo.LoginVO;
import com.example.blogsystem.vo.UserVO;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final String LOGIN_TOKEN_KEY_PREFIX = "login:token:";

    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(RegisterRequest request) {
        boolean usernameExists = lambdaQuery()
                .eq(User::getUsername, request.getUsername())
                .exists();
        if (usernameExists) {
            throw new BusinessException(HttpStatus.CONFLICT, "username already exists");
        }

        boolean emailExists = lambdaQuery()
                .eq(User::getEmail, request.getEmail())
                .exists();
        if (emailExists) {
            throw new BusinessException(HttpStatus.CONFLICT, "email already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        save(user);

        return UserVO.from(user);
    }

    @Override
    public LoginVO login(LoginRequest request) {
        User user = lambdaQuery()
                .eq(User::getEmail, request.getEmail())
                .one();
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "email or password is incorrect");
        }

        String token = jwtUtil.generateToken(user);
        // Redis stores the current token TTL, making token expiration easy to observe while learning deployment.
        redisTemplate.opsForValue().set(
                LOGIN_TOKEN_KEY_PREFIX + user.getId(),
                token,
                Duration.ofMillis(jwtUtil.getExpirationMs()));

        return LoginVO.builder()
                .token(token)
                .user(UserVO.from(user))
                .build();
    }
}
