package com.saucedemo.lib.utils;

import org.openqa.selenium.Cookie;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class GenericUtils {

    public static Map<String, String> transformCookie(Set<Cookie> cookies) {
        Map<String, String> cookieMap = new HashMap<>();
        for (Cookie cookie : cookies) {
            cookieMap.put(cookie.getName(), cookie.getValue());
        }
        return cookieMap;
    }
}
