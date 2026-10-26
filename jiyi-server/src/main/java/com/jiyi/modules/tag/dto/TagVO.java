package com.jiyi.modules.tag.dto;

/**
 * 标签的轻量展示结构，记录卡片、笔记卡片里都要塞。
 * 只给前端渲染要用的字段，别把 userId 这类内部字段漏出去。
 */
public class TagVO {

    private Long id;
    private String name;
    private String color;

    public TagVO() {
    }

    public TagVO(Long id, String name, String color) {
        this.id = id;
        this.name = name;
        this.color = color;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
