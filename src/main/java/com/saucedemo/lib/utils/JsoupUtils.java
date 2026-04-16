package com.saucedemo.lib.utils;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;

public class JsoupUtils {

    public static Document getDocument(String url) throws IOException {
        return Jsoup.connect(url).get();
    }

    public static String getTitle(String url) throws IOException {
        Document doc = getDocument(url);
        return doc.title();
    }

    public static String getTextBySelector(String url, String cssSelector) throws IOException {
        Document doc = getDocument(url);
        return doc.select(cssSelector).text();
    }
}
