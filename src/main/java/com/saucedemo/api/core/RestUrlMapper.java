package com.saucedemo.api.core;

import com.saucedemo.lib.base.BaseConfig;

/**
 * Centralized URL mapper for all API endpoints.
 * Replace placeholder paths with actual application endpoints.
 */
public enum RestUrlMapper {

    // Auth
    LOGIN("/api/v1/auth/login"),
    LOGOUT("/api/v1/auth/logout"),
    USER_PROFILE("/api/v1/user/profile"),

    // Products
    PRODUCTS_LIST("/api/v1/products"),
    PRODUCT_BY_ID("/api/v1/products/{id}"),

    // Cart
    CART("/api/v1/cart"),
    CART_ADD("/api/v1/cart/add"),
    CART_REMOVE("/api/v1/cart/remove"),

    // Orders
    ORDERS("/api/v1/orders"),
    ORDER_BY_ID("/api/v1/orders/{id}"),

    // Health
    HEALTH_CHECK("/api/v1/health"),
    VERSION("/api/v1/version");

    private final String urlPath;

    RestUrlMapper(String urlPath) {
        this.urlPath = urlPath;
    }

    public String getURLPath() {
        return getApiBaseUrl() + urlPath;
    }

    public String getPath() {
        return urlPath;
    }

    public static String getApiBaseUrl() {
        return BaseConfig.getBaseUrl().replaceAll("/$", "");
    }

    public static String getUIBaseURL() {
        return BaseConfig.getBaseUrl();
    }
}
