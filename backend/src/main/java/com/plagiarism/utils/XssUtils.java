package com.plagiarism.utils;

import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class XssUtils {

    /**
     * HTML转义
     */
    public static String escapeHtml(String input) {
        if (!StringUtils.hasText(input)) {
            return input;
        }

        StringBuilder result = new StringBuilder();
        for (char c : input.toCharArray()) {
            switch (c) {
                case '<':
                    result.append("&lt;");
                    break;
                case '>':
                    result.append("&gt;");
                    break;
                case '&':
                    result.append("&amp;");
                    break;
                case '"':
                    result.append("&quot;");
                    break;
                case '\'':
                    result.append("&#x27;");
                    break;
                case '/':
                    result.append("&#x2F;");
                    break;
                default:
                    result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * 脚本过滤
     */
    public static String filterScript(String input) {
        if (!StringUtils.hasText(input)) {
            return input;
        }

        // 过滤script标签
        input = input.replaceAll("<script.*?>.*?</script>", "")
                     .replaceAll("javascript:", "")
                     .replaceAll("onload=", "")
                     .replaceAll("onclick=", "")
                     .replaceAll("onerror=", "");

        return escapeHtml(input);
    }

    /**
     * SQL注入防护
     */
    public static String filterSqlInjection(String input) {
        if (!StringUtils.hasText(input)) {
            return input;
        }

        // 过滤SQL注入关键词
        String[] sqlKeywords = {
            "SELECT", "INSERT", "UPDATE", "DELETE", "DROP", "UNION",
            "OR", "AND", "EXEC", "SHUTDOWN", "DECLARE"
        };

        for (String keyword : sqlKeywords) {
            input = input.replaceAll(keyword, "");
        }

        return input;
    }

    /**
     * 综合过滤
     */
    public static String filter(String input) {
        if (!StringUtils.hasText(input)) {
            return input;
        }

        return filterScript(filterSqlInjection(input));
    }

    /**
     * 过滤危险字符列表
     */
    public static List<String> filterDangerousChars(String input) {
        List<String> dangerousChars = new ArrayList<>();
        if (!StringUtils.hasText(input)) {
            return dangerousChars;
        }

        for (char c : input.toCharArray()) {
            if (c < 32 || c > 126) { // 控制字符
                dangerousChars.add(String.valueOf(c));
            }
        }

        return dangerousChars;
    }
}