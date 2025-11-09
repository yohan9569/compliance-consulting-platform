/*
 * 참고: 이 클래스는 B팀 동료가 작성한 공용 Envers용 커스텀 엔티티입니다.
 * 데이터 변경 이력(Revision)에 추가적인 정보를 담기 위해 사용됩니다.
 */
package com.kybodts.kybodts.common.utils;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.io.Serial;
import java.io.Serializable;
import java.text.DateFormat;
import java.util.Date;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.envers.RevisionEntity;
import org.hibernate.envers.RevisionNumber;
import org.hibernate.envers.RevisionTimestamp;

@Getter
@Entity
@RevisionEntity
@Table(name = "revision_info")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomRevisionEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L; //invalidClassException 방지

    @Id
    @Column
    @RevisionNumber
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @RevisionTimestamp
    @Column(name = "REVSTMP")
    @EqualsAndHashCode.Include
    private Long timestamp;

    @Transient
    public Date getRevisionDate() {
        return new Date(timestamp);
    }

    @Override
    public String toString() {
        return String.format("LongRevisionEntity(id = %d, revisionDate = %s)",
                id, DateFormat.getDateTimeInstance()
                        .format(getRevisionDate()));
    }
}
