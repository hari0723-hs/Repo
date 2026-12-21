package com.workpulse.common;

import java.util.UUID;

public final class TenantContext {
    private static final ThreadLocal<AuthenticatedUser> CURRENT_USER = new ThreadLocal<>();

    private TenantContext() {}

    public static void set(AuthenticatedUser user) {
        CURRENT_USER.set(user);
    }

    public static AuthenticatedUser get() {
        return CURRENT_USER.get();
    }

    public static AuthenticatedUser requireUser() {
        AuthenticatedUser user = CURRENT_USER.get();
        if (user == null) {
            throw ApiException.unauthorized("Authentication required");
        }
        return user;
    }

    public static UUID requireTenantId() {
        return requireUser().tenantId();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
