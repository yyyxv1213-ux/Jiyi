package com.jiyi.security;

import com.jiyi.common.BizException;
import com.jiyi.common.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 取当前登录用户的小工具。
 * 所有业务 service 查数据都要先拿 userId 做隔离，不然会串号。
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser)) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return (LoginUser) auth.getPrincipal();
    }

    public static Long userId() {
        return currentUser().getUserId();
    }
}
