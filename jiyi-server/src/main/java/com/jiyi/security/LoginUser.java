package com.jiyi.security;

import java.io.Serializable;

/**
 * 认证通过后放进 SecurityContext 的登录用户信息。
 * 这里只放最小字段，别把整个 SysUser 塞进来，不然后面改实体还得跟着改权限逻辑。
 */
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private String username;

    public LoginUser() {
    }

    public LoginUser(Long userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
