package com.jiyi.modules.user.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 资料更新入参。用户名不让改，改起来牵扯登录，没必要。
 */
public class ProfileRequest {

    @NotBlank(message = "昵称不能为空")
    @Size(max = 32, message = "昵称最多 32 个字")
    private String nickname;

    @Size(max = 255, message = "头像地址太长了")
    private String avatar;

    @Size(max = 200, message = "签名最多 200 个字")
    private String signature;

    @Size(max = 200, message = "宣言最多 200 个字")
    private String motto;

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
}
