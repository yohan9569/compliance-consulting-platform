/*
 * 참고: 이 클래스는 A팀에서 작성한 공용 날짜/시간 파싱 유틸리티입니다.
 */
package com.kybodts.kybodts.common.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ParseDateTime {

    public static LocalDateTime dateFomat(String input, boolean isEnd) {
        if (input == null || input.isEmpty()) {
            return null;
        }

        try {
            return LocalDateTime.parse(input, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (DateTimeParseException e1) {
            try {
                return LocalDateTime.parse(input + (isEnd ? " 23:59" : " 00:00"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            } catch (DateTimeParseException e2) {
                throw new IllegalArgumentException("날짜 포맷이 올바르지 않습니다. (예: yyyy-MM-dd 또는 yyyy-MM-dd HH:mm)");
            }
        }
    }

    public static String dateFormat(LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public static String dateFormatOrNull(LocalDateTime dateTime) {
        return dateTime == null ? null : dateFormat(dateTime);
    }
}
