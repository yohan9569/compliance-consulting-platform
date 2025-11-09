/*
 * 참고: 이 DTO는 API 응답의 일관된 형식을 위해 사용되는 공용 클래스입니다.
 */
package com.kybodts.kybodts.dto.standard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseDto<T> {
    private HttpStatus status;  // HTTP 상태 코드
    private String message;  // 메시지
    private T data;          // 응답 데이터

    public static <T> ResponseDto<T> success(HttpStatus status, String message, T data) {
        return new ResponseDto<>(status, message, data);
    }

    public static <T> ResponseDto<T> success(HttpStatus status, String message) {
        return new ResponseDto<>(status, message, null);
    }

    public static <T> ResponseDto<T> error(HttpStatus status, String message, T data) {
        return new ResponseDto<>(status, message, data);
    }

}
