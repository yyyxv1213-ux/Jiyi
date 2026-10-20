package com.jiyi.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户已获得的徽章。同一个徽章只发一次，靠唯一索引兜底。
 */
@TableName("user_badge")
public class UserBadge implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String badgeCode;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime achieveTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getBadgeCode() {
        return badgeCode;
    }

    public void setBadgeCode(String badgeCode) {
        this.badgeCode = badgeCode;
    }

    public LocalDateTime getAchieveTime() {
        return achieveTime;
    }

    public void setAchieveTime(LocalDateTime achieveTime) {
        this.achieveTime = achieveTime;
    }
}
