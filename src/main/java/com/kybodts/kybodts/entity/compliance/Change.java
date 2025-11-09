package com.kybodts.kybodts.entity.compliance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.kybodts.kybodts.common.utils.BaseTimeEntity;
import com.kybodts.kybodts.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Where;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

@Getter
@Entity
@Audited
@Where(clause = "is_deleted = false")
@Table(name = "change_log")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Change extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "content", nullable = false, length = 500)
    private String content; // 내용

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @JsonIgnore // 무한 순환 방지
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "compliance_request_id", nullable = false)
    private ComplianceRequest complianceRequest; // 컴플라이언스요청 - 변경사항 : 컴플라이언스요청 (N:1)

    @ManyToOne(fetch = FetchType.EAGER)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // 변경자 - 변경사항 : 유저통합 (N:1)

    private Change(String content, ComplianceRequest complianceRequest, User user) {
        this.content = content;
        this.complianceRequest = complianceRequest;
        this.user = user;
    }

    public static Change create(String content, ComplianceRequest complianceRequest, User user) {
        return new Change(content, complianceRequest, user);
    }

}
