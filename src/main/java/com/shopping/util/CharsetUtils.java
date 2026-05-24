package com.shopping.util;

import java.text.Normalizer;
import java.util.regex.Pattern;

public class CharsetUtils {

    public static String removeUnicode(String str) {
        if (str == null) return "";
        
        String lower = str.toLowerCase();
        
        // Manual replacements for Vietnamese letters to match custom Node.js module behaviour
        lower = lower.replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a");
        lower = lower.replaceAll("[èéẹẻẽêềếệểễ]", "e");
        lower = lower.replaceAll("[ìíịỉĩ]", "i");
        lower = lower.replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o");
        lower = lower.replaceAll("[ùúụủũưừứựửữ]", "u");
        lower = lower.replaceAll("[ỳýỵỷỹ]", "y");
        lower = lower.replaceAll("đ", "d");
        
        // Replace spaces and dots with hyphens
        lower = lower.replaceAll(" ", "-");
        lower = lower.replaceAll("\\.", "-");
        
        // Remove multiple consecutive hyphens
        lower = lower.replaceAll("-+", "-");
        
        return lower;
    }
}
