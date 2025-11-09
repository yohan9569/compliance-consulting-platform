/*
 * 참고: 이 DTO는 API 응답의 일관된 형식을 위해 사용되는 공용 클래스입니다.
 * 특히 커스텀 에러 코드를 포함하는 실패 응답을 위해 사용됩니다.
 */
package com.kybodts.kybodts.dto.standard;

import com.kybodts.kybodts.exception.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseErrorDto<T> {
    private String status;  // 커스텀 예외 코드
    private String message;  // 메시지
    private T data;          // 응답 데이터


    public static <T> ResponseErrorDto<T> of(String customCode, String message, T data) {
        return new ResponseErrorDto<>(customCode, message, data);
    }
}

