/*
 * 참고: 이 클래스는 A팀에서 작성한 공용 JPA Audit용 추상 클래스입니다.
 * 모든 엔티티가 상속받아 생성/수정 시간을 자동으로 기록하는 데 사용됩니다.
 */
package com.kybodts.kybodts.common.utils;

import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;


@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
@Getter
@Setter
public class BaseTimeEntity {
  @CreatedDate
  @Column(name = "created_at", updatable = false)
  private LocalDateTime createdAt; // 생성 일시

  @LastModifiedDate
  @Column(name = "last_modified_at")
  private LocalDateTime lastModifiedAt; // 최종 수정 일시
}