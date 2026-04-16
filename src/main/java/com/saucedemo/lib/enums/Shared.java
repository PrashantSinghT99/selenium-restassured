package com.saucedemo.lib.enums;

import java.util.HashMap;
import java.util.Map;

public enum Shared {

    COOKIES("cookies"),
    AUTH_TOKEN("auth_token"),
    SESSION_ID("session_id");

    private final String fieldName;

    @SuppressWarnings("rawtypes")
    private static final ThreadLocal sharedValues = new ThreadLocal() {
        public Object initialValue() {
            return new HashMap<>();
        }
    };

    Shared(String field) {
        fieldName = field;
    }

    @SuppressWarnings("unchecked")
    public void setValue(Object value) {
        Map<String, Object> shareData = (Map<String, Object>) sharedValues.get();
        shareData.put(fieldName, value);
    }

    @SuppressWarnings("unchecked")
    public Object getValue() {
        Map<String, Object> shareData = (Map<String, Object>) sharedValues.get();
        return shareData.get(fieldName);
    }

    public static void tearDown() {
        sharedValues.remove();
    }
}
