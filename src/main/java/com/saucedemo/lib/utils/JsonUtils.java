package com.saucedemo.lib.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.jayway.jsonpath.JsonPath;

public class JsonUtils {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static String prettyPrint(String json) {
        JsonElement element = JsonParser.parseString(json);
        return GSON.toJson(element);
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        return GSON.fromJson(json, clazz);
    }

    public static String toJson(Object obj) {
        return GSON.toJson(obj);
    }

    public static <T> T readJsonPath(String json, String path) {
        return JsonPath.read(json, path);
    }

    public static String readJsonPathAsString(String json, String path) {
        Object value = JsonPath.read(json, path);
        return value != null ? value.toString() : null;
    }
}
