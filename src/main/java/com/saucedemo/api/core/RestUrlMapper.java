package com.saucedemo.api.core;

import com.saucedemo.lib.base.BaseConfig;

public enum RestUrlMapper {

    AUTH("/auth"),
    BOOKINGS("/booking"),
    HEALTH("/ping");

    private final String path;

    RestUrlMapper(String path) {
        this.path = path;
    }

    public String getUrl() {
        return BaseConfig.getApiBaseUrl() + path;
    }

    public String getUrl(String resourceId) {
        return getUrl() + "/" + resourceId;
    }

    public String getPath() {
        return path;
    }
}
