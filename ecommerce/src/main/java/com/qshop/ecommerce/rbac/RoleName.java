package com.qshop.ecommerce.rbac;

import java.util.EnumSet;
import java.util.Set;

public enum RoleName {
    CUSTOMER(EnumSet.of(
            AppPermission.PRODUCT_READ,
            AppPermission.ORDER_READ,
            AppPermission.PAYMENT_CREATE,
            AppPermission.ACCOUNT_READ
    )),
    STAFF(EnumSet.of(
            AppPermission.PRODUCT_READ,
            AppPermission.ORDER_READ,
            AppPermission.ORDER_MANAGE,
            AppPermission.PAYMENT_CREATE,
            AppPermission.ACCOUNT_READ,
            AppPermission.USER_READ
    )),
    ADMIN(EnumSet.allOf(AppPermission.class));

    private final Set<AppPermission> grants;

    RoleName(Set<AppPermission> grants) {
        this.grants = Set.copyOf(grants);
    }

    public Set<AppPermission> grants() {
        return grants;
    }
}
