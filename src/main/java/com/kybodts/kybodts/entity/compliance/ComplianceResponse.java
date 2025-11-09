package com.kybodts.kybodts.entity.compliance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.kybodts.kybodts.common.utils.BaseTimeEntity;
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
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;

@Getter
@Entity
@Audited
@Table(name = "compliance_response")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ComplianceResponse extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 응답ID

    @Column(name = "note", length = 500)
    private String note; // 비고

    @Enumerated(EnumType.STRING)
    @Column(name = "answer", nullable = false)
    private ComplianceResponseAnswer answer = ComplianceResponseAnswer.UNSELECTED; //enum


    @OneToMany(mappedBy = "complianceResponse", fetch = FetchType.LAZY)
    private List<ComplianceAttachment> files = new ArrayList<>(); // 첨부파일 - 응답 : 첨부파일 (1:N)

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "compliance_request_id", nullable = false)
    private ComplianceRequest complianceRequest; //컴플라이언스요청 - 응답 : 컴플라이언스요청 (N:1)

    @JsonIgnore // 무한 순환 방지
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "response_node_registry_id", nullable = false)
    private ResponseNodeRegistry responseNodeRegistry; // 세부항목별응답 - 응답 : 세부항목응답 맵핑 테이블 (N:1)

    private ComplianceResponse(String note, ComplianceRequest complianceRequest,
            ResponseNodeRegistry responseNodeRegistry, ComplianceResponseAnswer answer) {
        this.note = note;
        this.complianceRequest = complianceRequest;
        this.responseNodeRegistry = responseNodeRegistry;
        this.answer = answer;
    }

    public static ComplianceResponse create(String note, ComplianceRequest complianceRequest,
            ResponseNodeRegistry responseNodeRegistry, ComplianceResponseAnswer answer) {
        return new ComplianceResponse(note, complianceRequest, responseNodeRegistry, answer);
    }

    public void changeAnswer(ComplianceResponseAnswer answer) {
        this.answer = answer;
    }
}
