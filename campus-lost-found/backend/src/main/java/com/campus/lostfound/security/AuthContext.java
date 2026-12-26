package com.campus.lostfound.security;

import com.campus.lostfound.common.BusinessException;

/**
 * 保存当前请求的登录用户信息，由 AuthInterceptor 注入并在请求结束时清理。
 */
public final class AuthContext {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    public static CurrentUser get() {
        return HOLDER.get();
    }

    public static CurrentUser requireUser() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw BusinessException.unauthorized("请先登录");
        }
        return user;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
