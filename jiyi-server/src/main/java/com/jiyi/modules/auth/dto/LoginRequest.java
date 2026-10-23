package com.jiyi.modules.auth.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 登录入参。这里只认用户名 + 密码，不做手机号/微信登录。
 */
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(max = 64, message = "用户名太长了")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(max = 64, message = "密码太长了")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
