package com.kybodts.kybodts.repository;

import com.kybodts.kybodts.entity.compliance.ManagerAssignment;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ManagerAssignmentRepository extends JpaRepository<ManagerAssignment, Long> {

    // 컴플라이언스 요청의 업무담당자 목록 가져오기 - iso27001
    @Query(value = """
            SELECT DISTINCT ma.*
            FROM manager_assignment ma
            JOIN user u ON ma.manager_id = u.user_id
            JOIN assignment_node_registry anr ON ma.assignment_node_registry_id = anr.id
            JOIN iso27001_2depth is2 ON anr.id = is2.assignment_node_registry_id
            WHERE ma.compliance_request_id = :complianceId
            """, nativeQuery = true)
    List<ManagerAssignment> findByComplianceIdForIso27001(@Param("complianceId") Long complianceId);

    // 컴플라이언스 요청의 업무담당자 목록 가져오기 - isms-p
    @Query(value = """
            SELECT DISTINCT ma.*
            FROM manager_assignment ma
            JOIN user u ON ma.manager_id = u.user_id
            JOIN assignment_node_registry anr ON ma.assignment_node_registry_id = anr.id
            JOIN isms_p_2depth ip2 ON anr.id = ip2.assignment_node_registry_id
            WHERE ma.compliance_request_id = :complianceId
            """, nativeQuery = true)
    List<ManagerAssignment> findByComplianceIdForIsmsP(@Param("complianceId") Long complianceId);


    // 컴플라이언스 요청에 업무담당자가 배정되어 있는지 확인
    @Query("SELECT ma FROM ManagerAssignment ma "
            + "WHERE ma.complianceRequest.id = :complianceId "
            + "AND ma.assignmentNodeRegistry.id = :assignmentNodeRegistryId "
            + "AND ma.managerNumber = :managerNumber "
            + "AND ma.isDeleted = false")
    ManagerAssignment findByComplianceIdAndNodeAndManagerNumber(
            @Param("complianceId") Long complianceId,
            @Param("assignmentNodeRegistryId") Integer assignmentNodeRegistryId,
            @Param("managerNumber") Byte managerNumber
    );

    @Query("SELECT ma.complianceRequest.id FROM ManagerAssignment ma WHERE ma.manager.id = :managerId AND ma.isDeleted = false")
    List<Long> findComplianceRequestIdsByManagerId(@Param("managerId") Long managerId);

    // lastModifiedAt 조회
    @Query("""
            SELECT MAX(ma.lastModifiedAt)
            FROM ManagerAssignment ma
            WHERE ma.complianceRequest.id = :complianceId
            AND ma.assignmentNodeRegistry.id = :assignmentNodeRegistryId
            """)
    LocalDateTime findLastModifiedAt(
            @Param("complianceId") Long complianceId,
            @Param("assignmentNodeRegistryId") Integer assignmentNodeRegistryId
    );
}
