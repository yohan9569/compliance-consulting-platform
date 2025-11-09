/*
 * 참고: 이 DTO는 API 요청(Request)의 일관된 형식을 위해 사용되는 공용 클래스입니다.
 */
package com.kybodts.kybodts.dto.standard;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RequestDto<T> {
  private T data;
  public static <T> RequestDto<T> from(T data) {
    return new RequestDto<>(data);
  }
}
