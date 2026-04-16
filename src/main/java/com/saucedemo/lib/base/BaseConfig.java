package com.saucedemo.lib.base;

public class BaseConfig {

    private static final String DEFAULT_BASE_URL = "https://www.saucedemo.com/";
    private static final String DEFAULT_USERNAME = "standard_user";
    private static final String DEFAULT_PASSWORD = "secret_sauce";

    public static String getBaseUrl() {
        String url = System.getenv("BASE_URL");
        return (url != null && !url.isEmpty()) ? url : DEFAULT_BASE_URL;
    }

    public static String getDefaultUsername() {
        String user = System.getenv("SAUCE_USERNAME");
        return (user != null && !user.isEmpty()) ? user : DEFAULT_USERNAME;
    }

    public static String getDefaultPassword() {
        String pwd = System.getenv("SAUCE_PASSWORD");
        return (pwd != null && !pwd.isEmpty()) ? pwd : DEFAULT_PASSWORD;
    }

    public static String getEnvironment() {
        String env = System.getenv("TEST_ENV");
        return (env != null && !env.isEmpty()) ? env : "default";
    }
}
