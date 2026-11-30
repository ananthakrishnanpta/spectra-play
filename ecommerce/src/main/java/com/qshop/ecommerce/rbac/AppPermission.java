package com.qshop.ecommerce.rbac;

public enum AppPermission {
    PRODUCT_READ("product:read"),
    PRODUCT_WRITE("product:write"),
    PRODUCT_DELETE("product:delete"),
    ORDER_READ("order:read"),
    ORDER_MANAGE("order:manage"),
    PAYMENT_CREATE("payment:create"),
    ACCOUNT_READ("account:read"),
    USER_READ("user:read"),
    USER_MANAGE("user:manage");

    private final String key;

    AppPermission(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }
}
