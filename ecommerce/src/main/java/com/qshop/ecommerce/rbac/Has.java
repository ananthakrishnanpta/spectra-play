package com.qshop.ecommerce.rbac;

public final class Has {

    public static final String PRODUCT_WRITE = "hasAuthority('product:write')";
    public static final String ORDER_READ = "hasAuthority('order:read')";
    public static final String PAYMENT_CREATE = "hasAuthority('payment:create')";
    public static final String ACCOUNT_READ = "hasAuthority('account:read')";
    public static final String USER_READ = "hasAuthority('user:read')";
    public static final String USER_MANAGE = "hasAuthority('user:manage')";

    private Has() {
    }
}
