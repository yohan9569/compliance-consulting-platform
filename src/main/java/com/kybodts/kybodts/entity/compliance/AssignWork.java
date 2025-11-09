package com.kybodts.kybodts.entity.compliance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.kybodts.kybodts.common.utils.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;

@Getter
@Entity
@Audited
@Table(name = "assign_work")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssignWork extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "deadline")
    private LocalDateTime deadline;

    @Column(name = "isDone")
    private Boolean isDone = false; // Enum -> Boolean으로 변경

    @JsonIgnore // 무한 순환 방지
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "compliance_request_id", nullable = false)
    private ComplianceRequest complianceRequest; // 컴플라이언스요청 - 상태값 : 컴플라이언스요청 (N:1)

    @JsonIgnore // 무한 순환 방지
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assignment_node_registry_id", nullable = false)
    private AssignmentNodeRegistry assignmentNodeRegistry; // 항목노드매핑 - 상태값 : 항목노드매핑 (N:1)

    private AssignWork(LocalDateTime deadline, ComplianceRequest complianceRequest,
            AssignmentNodeRegistry assignmentNodeRegistry, Boolean isDone) {
        this.deadline = deadline;
        this.complianceRequest = complianceRequest;
        this.assignmentNodeRegistry = assignmentNodeRegistry;
        this.isDone = isDone;
    }

    public static AssignWork create(LocalDateTime deadline, ComplianceRequest complianceRequest,
            AssignmentNodeRegistry assignmentNodeRegistry, Boolean isDone) {
        return new AssignWork(deadline, complianceRequest, assignmentNodeRegistry, isDone);
    }

    public void changeDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public void changeIsDone(Boolean isDone) {
        this.isDone = isDone;
    }
}
