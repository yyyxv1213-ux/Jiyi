package com.jiyi.common;

/**
 * 业务错误码。
 * 段位大致这么分的：4 万开头是请求方的问题，5 万开头是我们自己这边的问题。
 * 前端拿 code 做判断，message 直接展示，所以文案写得像人话一点。
 */
public enum ErrorCode {

    PARAM_INVALID(40001, "提交的内容有点问题，检查一下再试"),
    UNAUTHORIZED(40101, "登录状态失效了，重新登录一下吧"),
    LOGIN_FAILED(40104, "用户名或密码不对"),
    FORBIDDEN(40301, "这条数据不属于你，不能动"),
    RESOURCE_NOT_FOUND(40400, "要找的东西不在了"),
    USER_NOT_FOUND(40401, "用户不存在"),
    USERNAME_EXISTS(40901, "这个用户名已经被人用了"),
    GROWTH_RANGE_INVALID(40011, "成长值只能是 0 到 10"),
    MOOD_RANGE_INVALID(40012, "情绪值只能是 -5 到 5"),

    SERVER_ERROR(50000, "服务器有点忙，稍后再试"),
    DB_ERROR(50001, "数据库操作失败了"),

    GOAL_DEADLINE_INVALID(40021, "目标截止时间不能早于今天"),
    TODO_ALREADY_DONE(40031, "这条待办已经完成了"),
    BACKUP_FORMAT_ERROR(40041, "备份文件格式不对，导入失败");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
