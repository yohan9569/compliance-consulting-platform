/*
 * 참고: 이 DTO는 API 응답의 일관된 형식을 위해 사용되는 공용 클래스입니다.
 * 특히 페이지네이션(Pagination)이 포함된 목록 조회 응답에 사용됩니다.
 */
package com.kybodts.kybodts.dto.standard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PageResponseDto<T> {
    private HttpStatus status;      // HTTP 상태 코드 todo:: 나중에 HTTP STATUS 타입으로
    private String message;  // 메시지
    private PageDto pagination; // 페이지네이션 정보
    private T data;          // 응답 데이터

    public static <T> PageResponseDto<T> success(PageDto pagination, T data) {
        return new PageResponseDto<>(HttpStatus.OK, "요청이 성공", pagination, data);
    }
}
