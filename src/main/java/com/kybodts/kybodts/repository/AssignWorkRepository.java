package com.kybodts.kybodts.repository;

import com.kybodts.kybodts.dto.compliance.TaskCountDto;
import com.kybodts.kybodts.entity.compliance.AssignWork;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AssignWorkRepository extends JpaRepository<AssignWork, Long> {

    // 완료, 미완료된 업무 수 계산
    @Query("""
                SELECT new com.kybodts.kybodts.dto.compliance.TaskCountDto(
                    a.complianceRequest.id,
                    SUM(CASE WHEN a.isDone = true THEN 1 ELSE 0 END),
                    SUM(CASE WHEN a.isDone = false THEN 1 ELSE 0 END)
                )
                FROM AssignWork a
                WHERE a.complianceRequest.id IN (:complianceRequestIds)
                GROUP BY a.complianceRequest.id
            """)
    List<TaskCountDto> countTaskStatusByComplianceRequestId(
            @Param("complianceRequestIds") List<Long> complianceRequestIds);

    @Query("""
                SELECT new com.kybodts.kybodts.dto.compliance.TaskCountDto(
                    a.complianceRequest.id,
                    SUM(CASE WHEN a.isDone = true THEN 1 ELSE 0 END),
                    SUM(CASE WHEN a.isDone = false THEN 1 ELSE 0 END)
                )
                FROM AssignWork a
                WHERE a.complianceRequest.id = :complianceRequestId
            """)
    TaskCountDto countTaskStatusByComplianceRequestId(@Param("complianceRequestId") Long complianceRequestId);


    // 요청 한 건의 업무들 - iso27001
    @Query(value = """
            SELECT DISTINCT aw.*
            FROM assign_work aw
            JOIN assignment_node_registry anr ON aw.assignment_node_registry_id = anr.id
            JOIN iso27001_2depth is2 ON anr.id = is2.assignment_node_registry_id
            WHERE aw.compliance_request_id = :complianceId
            """, nativeQuery = true)
    List<AssignWork> findByComplianceIdForIso27001(Long complianceId);

    // 요청 한 건의 업무들 - isms-p
    @Query(value = """
            SELECT DISTINCT aw.*
            FROM assign_work aw
            JOIN assignment_node_registry anr ON aw.assignment_node_registry_id = anr.id
            JOIN isms_p_2depth ip2 ON anr.id = ip2.assignment_node_registry_id
            WHERE aw.compliance_request_id = :complianceId
            """, nativeQuery = true)
    List<AssignWork> findByComplianceIdForIsmsP(Long complianceId);


    // lastModifiedAt 조회
    @Query("""
            SELECT aw.lastModifiedAt
            FROM AssignWork aw
            WHERE aw.complianceRequest.id = :complianceId
            AND aw.assignmentNodeRegistry.id = :assignmentNodeRegistryId
            """)
    LocalDateTime findLastModifiedAt(
            @Param("complianceId") Long complianceId,
            @Param("assignmentNodeRegistryId") Integer assignmentNodeRegistryId
    );

    // assignWork 조회
    @Query("""
            SELECT aw
            FROM AssignWork aw
            WHERE aw.complianceRequest.id = :complianceId
            AND aw.assignmentNodeRegistry.id = :assignmentNodeRegistryId
            """)
    AssignWork findByComplianceIdAndNode(
            @Param("complianceId") Long complianceId,
            @Param("assignmentNodeRegistryId") Integer assignmentNodeRegistryId
    );
}
