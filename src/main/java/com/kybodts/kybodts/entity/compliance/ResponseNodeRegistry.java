/*
 * [설계 포인트] 다형성 연관관계 (Polymorphic Association)
 *
 * 이 엔티티는 다형적 연관관계의 핵심 구현체 중 하나입니다.
 * ISMS-P, ISO27001 등 서로 다른 구조를 가진 템플릿의 각 항목(Node)에 대해
 * 공통적인 '응답(Response)'을 매핑하는 역할을 합니다.
 *
 * 이를 통해 새로운 템플릿이 추가되더라도, 응답 관련 로직의 변경 없이
 * 유연하게 확장할 수 있는 구조를 만들었습니다.
 */
package com.kybodts.kybodts.entity.compliance;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.envers.AuditMappedBy;
import org.hibernate.envers.Audited;

@Getter
@Entity
@Audited
@Table(name = "response_node_registry")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ResponseNodeRegistry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @AuditMappedBy(mappedBy = "responseNodeRegistry")
    @OneToMany(mappedBy = "responseNodeRegistry", fetch = FetchType.LAZY)
    private List<ComplianceResponse> complianceResponses = new ArrayList<>();

    @OneToOne(mappedBy = "responseNodeRegistry", fetch = FetchType.EAGER)
    private Iso27001FourthLevel iso27001FourthLevel;

    @OneToOne(mappedBy = "responseNodeRegistry", fetch = FetchType.EAGER)
    private IsmsPFourthLevel ismsPFourthLevel;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assignment_node_registry_id", nullable = false)
    private AssignmentNodeRegistry assignmentNodeRegistry;
}
