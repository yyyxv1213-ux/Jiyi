package com.jiyi.modules.user.dto;

import java.time.LocalDateTime;

/**
 * 个人资料展示用。
 * 注意这里不返回 password，谁都别图省事直接把实体丢出去。
 */
public class ProfileVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String signature;
    private String motto;
    private Integer totalGrowth;
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getMotto() {
        return motto;
    }

    public void setMotto(String motto) {
        this.motto = motto;
    }

    public Integer getTotalGrowth() {
        return totalGrowth;
    }

    public void setTotalGrowth(Integer totalGrowth) {
        this.totalGrowth = totalGrowth;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
