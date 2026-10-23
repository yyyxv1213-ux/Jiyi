package com.jiyi.modules.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiyi.common.BizException;
import com.jiyi.common.ErrorCode;
import com.jiyi.entity.SysUser;
import com.jiyi.entity.Tag;
import com.jiyi.mapper.SysUserMapper;
import com.jiyi.mapper.TagMapper;
import com.jiyi.modules.auth.dto.LoginRequest;
import com.jiyi.modules.auth.dto.RegisterRequest;
import com.jiyi.modules.auth.dto.TokenResponse;
import com.jiyi.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 登录注册。
 * 用户名是唯一登录标识，改的时候 DTO、service、前端表单要一起改，别只动一半。
 */
@Service
public class AuthService {

    private final SysUserMapper userMapper;
    private final TagMapper tagMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(SysUserMapper userMapper, TagMapper tagMapper,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.tagMapper = tagMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public void register(RegisterRequest request) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername()));
        if (count != null && count > 0) {
            throw new BizException(ErrorCode.USERNAME_EXISTS);
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname().trim());
        user.setTotalGrowth(0);
        user.setDeleted(0);
        userMapper.insert(user);

        // 新用户送两个标签，不然点进标签页空空的看着像坏了
        createDefaultTag(user.getId(), "日常", "#5B8C7B");
        createDefaultTag(user.getId(), "目标", "#4A7C9B");
    }

    public TokenResponse login(LoginRequest request) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername().trim()));
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.LOGIN_FAILED);
        }
        String token = jwtUtil.generate(user.getId(), user.getUsername());
        return new TokenResponse(token, user.getId(), user.getUsername(), user.getNickname(), user.getAvatar());
    }

    private void createDefaultTag(Long userId, String name, String color) {
        Tag tag = new Tag();
        tag.setUserId(userId);
        tag.setName(name);
        tag.setColor(color);
        tag.setDeleted(0);
        tagMapper.insert(tag);
    }
}
