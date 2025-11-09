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
@Table(name = "manager_assignment")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ManagerAssignment extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "manager_number")
    private Byte managerNumber; // 담당자 구분(1, 2, 3)

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @JsonIgnore // 무한 순환 방지
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "compliance_request_id", nullable = false)
    private ComplianceRequest complianceRequest; // 컴플라이언스 요청 아이디 - 담당자 : 컴플라이언스 요청 (N:1)

    @JsonIgnore // 무한 순환 방지
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assignment_node_registry_id", nullable = false)
    private AssignmentNodeRegistry assignmentNodeRegistry; // 담당자 중앙 채번 아이디 - 담당자 : 중앙채번 (N:1)

    @ManyToOne(fetch = FetchType.EAGER)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @JoinColumn(name = "manager_id", nullable = false)
    private User manager; // 담당자 - 담당자 : 유저통합본 (N:1)

    private ManagerAssignment(Byte managerNumber, ComplianceRequest complianceRequest,
            AssignmentNodeRegistry assignmentNodeRegistry, User manager) {
        this.managerNumber = managerNumber;
        this.complianceRequest = complianceRequest;
        this.assignmentNodeRegistry = assignmentNodeRegistry;
        this.manager = manager;
    }

    public static ManagerAssignment create(Byte managerNumber, ComplianceRequest complianceRequest,
            AssignmentNodeRegistry assignmentNodeRegistry, User manager) {
        return new ManagerAssignment(managerNumber, complianceRequest, assignmentNodeRegistry, manager);
    }

    public void changeManager(User manager) {
        this.manager = manager;
    }

    public void changeIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }
}
