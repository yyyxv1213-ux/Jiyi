package com.jiyi.modules.tag.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 标签入参。颜色不传后端给个默认的青绿。
 */
public class TagRequest {

    @NotBlank(message = "标签名不能为空")
    @Size(max = 32, message = "标签名最多 32 个字")
    private String name;

    private String color;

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
