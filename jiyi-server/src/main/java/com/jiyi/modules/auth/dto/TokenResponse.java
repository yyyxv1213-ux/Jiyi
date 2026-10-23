package com.jiyi.modules.auth.dto;

/**
 * 登录成功后返回的东西。前端拿到 token 存本地，后面每个请求都带上。
 * 顺手把用户基础信息带回去，省得登录完再请求一次 profile。
 */
public class TokenResponse {

    private String token;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;

    public TokenResponse() {
    }

    public TokenResponse(String token, Long userId, String username, String nickname, String avatar) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
        this.avatar = avatar;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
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

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
