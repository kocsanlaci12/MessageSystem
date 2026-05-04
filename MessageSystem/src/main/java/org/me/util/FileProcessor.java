package org.me.util;

import java.util.Base64;

public class FileProcessor {
    public static String process(String type, String content) {
        if ("text".equalsIgnoreCase(type)) {
            return "Words: " + content.trim().split("\\s+").length;
        } else if ("bmp".equalsIgnoreCase(type)) {
            return "BMP Size: " + content.length() + " bytes";
        }
        return "Unknown format";
    }
}