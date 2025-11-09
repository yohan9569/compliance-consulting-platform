/*
 * 참고: 이 엔티티는 다형적 구조를 보여주기 위한 또 다른 컴플라이언스 템플릿입니다.
 * 포트폴리오의 간결성과 비즈니스 로직 보호를 위해 내부 필드는 의도적으로 제거되었습니다.
 */
package com.kybodts.kybodts.entity.compliance;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

@Getter
@Entity
@Immutable
public class Iso27001SecondLevel {
    @Id
    private Integer id;
}
