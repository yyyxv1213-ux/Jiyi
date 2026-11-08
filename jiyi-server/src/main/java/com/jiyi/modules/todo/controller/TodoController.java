package com.jiyi.modules.todo.controller;

import com.jiyi.common.PageResult;
import com.jiyi.common.Result;
import com.jiyi.modules.todo.TodoService;
import com.jiyi.modules.todo.dto.TodoQuery;
import com.jiyi.modules.todo.dto.TodoRequest;
import com.jiyi.modules.todo.dto.TodoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "待办")
@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @Operation(summary = "待办列表")
    @GetMapping
    public Result<PageResult<TodoVO>> page(TodoQuery query) {
        return Result.ok(todoService.page(query));
    }

    @Operation(summary = "今明两天到期和已逾期的待办")
    @GetMapping("/due")
    public Result<List<TodoVO>> due() {
        return Result.ok(todoService.dueList());
    }

    @Operation(summary = "新增待办")
    @PostMapping
    public Result<Long> create(@Validated @RequestBody TodoRequest request) {
        return Result.ok(todoService.create(request));
    }

    @Operation(summary = "编辑待办")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Validated @RequestBody TodoRequest request) {
        todoService.update(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除待办")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        todoService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "完成待办")
    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        todoService.complete(id);
        return Result.ok();
    }

    @Operation(summary = "撤销完成")
    @PutMapping("/{id}/reopen")
    public Result<Void> reopen(@PathVariable Long id) {
        todoService.reopen(id);
        return Result.ok();
    }
}
