package com.saucedemo.lib.base;

public class BaseConfig {

    private static final String DEFAULT_BASE_URL = "https://www.saucedemo.com/";
    private static final String DEFAULT_USERNAME = "standard_user";
    private static final String DEFAULT_PASSWORD = "secret_sauce";
    private static final String DEFAULT_API_BASE_URL = "https://restful-booker.herokuapp.com";
    private static final String DEFAULT_API_USERNAME = "admin";
    private static final String DEFAULT_API_PASSWORD = "password123";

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

    public static String getApiBaseUrl() {
        return environmentValue("API_BASE_URL", DEFAULT_API_BASE_URL).replaceAll("/$", "");
    }

    public static String getApiUsername() {
        return environmentValue("API_USERNAME", DEFAULT_API_USERNAME);
    }

    public static String getApiPassword() {
        return environmentValue("API_PASSWORD", DEFAULT_API_PASSWORD);
    }

    private static String environmentValue(String name, String defaultValue) {
        String value = System.getenv(name);
        return value != null && !value.isBlank() ? value : defaultValue;
    }
}
