package com.enterprise.common.result;

import lombok.Getter;

/**
 * 状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),

    // 参数错误 1001-1999
    PARAM_IS_INVALID(1001, "参数无效"),
    PARAM_IS_BLANK(1002, "参数为空"),
    PARAM_TYPE_ERROR(1003, "参数类型错误"),
    PARAM_NOT_COMPLETE(1004, "参数缺失"),

    // 用户错误 2001-2999
    USER_NOT_LOGIN(2001, "用户未登录"),
    USER_LOGIN_ERROR(2002, "账号或密码错误"),
    USER_ACCOUNT_FORBIDDEN(2003, "账号已被禁用"),
    USER_NOT_EXIST(2004, "用户不存在"),
    USER_HAS_EXISTED(2005, "用户已存在"),
    USER_TOKEN_EXPIRED(2006, "Token已过期"),
    USER_TOKEN_INVALID(2007, "Token无效"),

    // 权限错误 3001-3999
    PERMISSION_NO_ACCESS(3001, "无访问权限"),

    // 系统错误 4001-4999
    SYSTEM_INNER_ERROR(4001, "系统内部错误"),
    SYSTEM_UNKNOWN_ERROR(4002, "系统未知错误"),

    // 数据错误 5001-5999
    DATA_NOT_FOUND(5001, "数据未找到"),
    DATA_IS_WRONG(5002, "数据有误"),
    DATA_ALREADY_EXISTED(5003, "数据已存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
