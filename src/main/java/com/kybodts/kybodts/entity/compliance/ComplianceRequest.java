package com.kybodts.kybodts.entity.compliance;

import com.kybodts.kybodts.common.utils.BaseTimeEntity;
import com.kybodts.kybodts.common.utils.ParseDateTime;
import com.kybodts.kybodts.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.envers.AuditMappedBy;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

@Getter
@Entity
@Audited
@Table(name = "compliance_request")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ComplianceRequest extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "start_at")
    private LocalDateTime startAt; // 시작일

    @Column(name = "end_at")
    private LocalDateTime endAt; // 종료일

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ComplianceRequestStatus status = ComplianceRequestStatus.APPLIED;  // enum

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "requester_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private User requester; // 요청자

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "general_manager")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private User generalManager; // 총괄담당자

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "template_id", nullable = false)
    private Template template; // 템플릿 아이디

    @AuditMappedBy(mappedBy = "complianceRequest")
    @OneToMany(mappedBy = "complianceRequest", fetch = FetchType.LAZY)
    private List<Comment> comments = new ArrayList<>(); // 코멘트

    @AuditMappedBy(mappedBy = "complianceRequest")
    @OneToMany(mappedBy = "complianceRequest", fetch = FetchType.LAZY)
    private List<Change> changes = new ArrayList<>(); // 변경사항

    @AuditMappedBy(mappedBy = "complianceRequest")
    @OneToMany(mappedBy = "complianceRequest", fetch = FetchType.LAZY)
    private List<AssignWork> assignWorks = new ArrayList<>();

    @AuditMappedBy(mappedBy = "complianceRequest")
    @OneToMany(mappedBy = "complianceRequest", fetch = FetchType.LAZY)
    private List<ManagerAssignment> managerAssignments = new ArrayList<>();

    public ComplianceRequest(LocalDateTime startAt, LocalDateTime endAt, User requester,
            User generalManager,
            Template template) {
        this.startAt = startAt;
        this.endAt = endAt;
        this.requester = requester;
        this.generalManager = generalManager;
        this.template = template;
    }

//    public static ComplianceRequest create(LocalDateTime startAt, LocalDateTime endAt,
//      User requester,
//      User generalManager,
//      Template template) {
//        return new ComplianceRequest(startAt, endAt, requester, generalManager, template);
//    }

    public User changeGeneralManager(User generalManager) {
        return this.generalManager = generalManager;
    }

    public LocalDateTime changeStartAt(String startAt) {
        return this.startAt = ParseDateTime.dateFomat(startAt, true);
    }

    public LocalDateTime changeEndAt(String endAt) {
        return this.endAt = ParseDateTime.dateFomat(endAt, true);
    }

    public ComplianceRequestStatus changeStatus(ComplianceRequestStatus status) {
        return this.status = status;
    }

    private boolean validationFieldValue() {
        return this.generalManager != null &&
                this.generalManager.getId() != null &&
                this.startAt != null &&
                this.endAt != null &&
                ComplianceRequestStatus.equalsAppliedStatus(this.status);
    }

    public void setState() {
        if (validationFieldValue()) {
            this.status = ComplianceRequestStatus.PROGRESS;
        }
    }
}
