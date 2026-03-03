package com.hotel.model.response.code;

import lombok.Getter;

/**
 * <p>
 * 通用的响应状态码
 */
@Getter
public enum CommonCode implements ResultCode {

    SUCCESS(true, 20000, "操作成功！"),
    INVALID_PARAM(false, 10001, "非法参数！"),
    UNAUTHENTICATED(false, 10002, "此操作需要登陆系统！"),
    FAIL(false, 11111, "操作失败！"),
    NOT_SUPPORT(true, 11112, "不支持的操作！"),
    TOKEN_ILLEGAL(false, 50008, "令牌无效！"),
    TOKEN_INVALID(false, 50012, "令牌已失效！"),
    TOKEN_EXPIRE(false, 50014, "令牌到期失效！"),

    LOGIN_ERROR(false, 10003, "登录失败！"),
    NO_ACCESS(false, 10004, "无访问权限！"),
    DATE_NOT_EXIST(false, 10005, "未查找到数据！"),
    METHOD_NOT_SUPPORTED(false, 10006, "请求方法不对 get or post ...！"),
    USER_EXISTED(false, 10007, "用户名已存在！"),
    USER_UN_EXISTED(false, 10008, "用户不存在！"),
    ROLE_BEING_USED(false, 10009, "该角色正在被使用，不能删除！"),
    PERMIT_BEING_USED(false, 10010, "该权限正在被使用，不能删除！"),
    ROLE_UN_EXISTED(false, 10011, "角色不存在！"),
    ROLE_REPEAT(false, 10012, "角色关键字重复，不能新增！"),
    PERMIT_REPEAT(false, 10013, "权限关键字重复，不能新增！"),
    PASSWORD_FAIL(false, 10014, "旧密码错误，不能修改密码！"),
    USER_NOT_FOUND(false, 10015, "用户信息不存在！"),
    USER_DISABLE(false, 10016, "用户已被禁用！"),
    ROLE_SYS(false, 10017, "请联系系统管理员授权！"),

    ZUUL_SERVER_ERROR(false, 55555, "系统繁忙，请稍后重试！"),
    SERVER_ERROR(false, 99999, "抱歉，系统异常，请稍后重试！");


    boolean success; // 操作是否成功
    int code; // 操作代码
    String message; // 提示信息

    CommonCode(boolean success, int code, String message) {
        this.success = success;
        this.code = code;
        this.message = message;
    }

    @Override
    public boolean success() {
        return success;
    }

    @Override
    public int code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }
}
