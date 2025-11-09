package com.kybodts.kybodts.repository;

import com.kybodts.kybodts.entity.compliance.ComplianceResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceResponseRepository extends JpaRepository<ComplianceResponse, Long> {

    /*
     * [성능 최적화] Native Query 사용
     *
     * 다형성 연관관계로 인해 여러 테이블을 동적으로 참조해야 하는 복잡한 조회 로직입니다.
     * JPA 자동 생성 쿼리나 JPQL만으로는 불필요한 JOIN이 발생하고 성능 저하가 심각했습니다.
     *
     * 이를 해결하기 위해, 각 템플릿 타입에 최적화된 Native Query를 직접 작성하여
     * 정확히 필요한 테이블만 JOIN 하도록 쿼리를 제어하고, 응답 속도를 크게 개선했습니다.
     */
    // 요청 한 건의 응답값들 - iso27001
    @Query(value = """
            SELECT DISTINCT cr.*
            FROM compliance_response cr
            LEFT JOIN compliance_attachment f ON cr.id = f.response_id
            JOIN response_node_registry rnr ON cr.response_node_registry_id = rnr.id
            JOIN iso27001_4depth fl ON fl.response_node_registry_id = rnr.id
            WHERE cr.compliance_request_id = :complianceId
            """, nativeQuery = true)
    List<ComplianceResponse> findByComplianceIdForIso27001(@Param("complianceId") Long complianceId);


    // 요청 한 건의 응답값들 - isms-p
    @Query(value = """
            SELECT DISTINCT cr.*
            FROM compliance_response cr
            LEFT JOIN compliance_attachment f ON cr.id = f.response_id
            JOIN response_node_registry rnr ON cr.response_node_registry_id = rnr.id
            JOIN isms_p_4depth fl ON fl.response_node_registry_id = rnr.id
            WHERE cr.compliance_request_id = :complianceId
            """, nativeQuery = true)
    List<ComplianceResponse> findByComplianceIdForIsmsP(@Param("complianceId") Long complianceId);

    // 응답 조회
    @Query("""
            SELECT res
            FROM ComplianceResponse res
            WHERE res.complianceRequest.id = :complianceId
            AND res.responseNodeRegistry.id = :responseNodeRegistryId
            """)
    ComplianceResponse findByComplianceIdAndNode(
            @Param("complianceId") Long complianceId,
            @Param("responseNodeRegistryId") Integer responseNodeRegistryId
    );

    // lastModifiedAt 조회
    @Query("""
            SELECT MAX(res.lastModifiedAt)
            FROM ComplianceResponse res
            WHERE res.complianceRequest.id = :complianceId
            AND res.responseNodeRegistry.assignmentNodeRegistry.id = :assignmentNodeRegistryId
            """)
    LocalDateTime findLastModifiedAt(
            @Param("complianceId") Long complianceId,
            @Param("assignmentNodeRegistryId") Integer assignmentNodeRegistryId
    );
}
