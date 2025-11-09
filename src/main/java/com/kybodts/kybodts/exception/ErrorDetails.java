package com.kybodts.kybodts.exception;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ErrorDetails {
  private LocalDateTime timestamp;
  private String path;
  private String exception;
  private String message;
  private String traceId; // 추적용 ID (옵션)
}