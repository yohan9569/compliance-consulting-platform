/*
 * 참고: 이 DTO는 API 응답의 일관된 형식을 위해 사용되는 공용 클래스입니다.
 * 페이지네이션 정보를 담는 데 사용됩니다.
 */
package com.kybodts.kybodts.dto.standard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PageDto {

    private long totalItems;   // 총 데이터 수
    private int totalPages;    // 총 페이지 수
    private int currentPage;   // 현재 페이지 번호
    private int offset;        // 페이지당 데이터 수

    public static PageDto from(Page<?> page) {
        return new PageDto(
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber() + 1,
                page.getSize()
        );
    }
}
