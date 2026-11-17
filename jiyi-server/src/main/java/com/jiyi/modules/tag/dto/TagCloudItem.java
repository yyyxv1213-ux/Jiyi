package com.jiyi.modules.tag.dto;

/**
 * 标签云的一项：标签本身 + 被用了多少次。
 * 次数是记录、笔记、待办三个地方加起来的总和。
 */
public class TagCloudItem {

    private Long id;
    private String name;
    private String color;
    private int useCount;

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

    public int getUseCount() {
        return useCount;
    }

    public void setUseCount(int useCount) {
        this.useCount = useCount;
    }
}
