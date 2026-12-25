package com.bangkim.cardsapi.logging;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LogSanitizer {

    private static final Pattern CARD_NUMBER = Pattern.compile("(?<!\\d)\\d(?:[ -]?\\d){12,18}(?!\\d)");
    private static final Pattern LINE_BREAKS = Pattern.compile("\\s*[\\r\\n]+\\s*");

    private LogSanitizer() {
    }

    public static String maskCardNumbers(String text) {
        return CARD_NUMBER.matcher(text).replaceAll(match -> {
            String digits = match.group().replaceAll("\\D", "");
            String lastFour = digits.substring(digits.length() - 4);
            return Matcher.quoteReplacement("*".repeat(digits.length() - 4) + lastFour);
        });
    }

    public static String forLog(String text) {
        return LINE_BREAKS.matcher(maskCardNumbers(text)).replaceAll(" ");
    }
}
