package com.jiyi.modules.achievement.dto;

import java.time.LocalDateTime;

/**
 * 徽章展示结构。
 * 没解锁的也要返回，前端画成灰色，让用户知道还有什么可以拿。
 */
public class BadgeVO {

    private String code;
    private String name;
    private String description;
    private String icon;
    private boolean achieved;
    private LocalDateTime achieveTime;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public boolean isAchieved() {
        return achieved;
    }

    public void setAchieved(boolean achieved) {
        this.achieved = achieved;
    }

    public LocalDateTime getAchieveTime() {
        return achieveTime;
    }

    public void setAchieveTime(LocalDateTime achieveTime) {
        this.achieveTime = achieveTime;
    }
}
