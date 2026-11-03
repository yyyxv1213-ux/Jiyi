package com.jiyi.modules.note.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 笔记本的新建/编辑入参。
 */
public class NoteBookRequest {

    @NotBlank(message = "笔记本名称不能为空")
    @Size(max = 64, message = "名称最多 64 个字")
    private String name;

    private Integer sortNo;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }
}
