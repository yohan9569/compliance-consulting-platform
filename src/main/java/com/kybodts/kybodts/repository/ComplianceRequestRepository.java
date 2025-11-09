package com.kybodts.kybodts.repository;

import com.kybodts.kybodts.entity.Company;
import com.kybodts.kybodts.entity.compliance.ComplianceRequest;
import com.kybodts.kybodts.entity.compliance.Template;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceRequestRepository extends JpaRepository<ComplianceRequest, Long>,
        JpaSpecificationExecutor<ComplianceRequest> {

    @Query(value = """
            SELECT CASE WHEN (
                EXISTS (
                    SELECT 1 FROM user u
                    WHERE u.user_id = :userId AND u.role_id IN (1, 2)
                ) OR EXISTS (
                    SELECT 1 FROM compliance_request cr
                    WHERE cr.id = :complianceId AND cr.general_manager = :userId
                ) OR EXISTS (
                    SELECT 1 FROM manager_assignment ma
                    WHERE ma.compliance_request_id = :complianceId AND ma.manager_id = :userId AND ma.is_deleted = false
                )
            ) THEN true ELSE false END
            """, nativeQuery = true)
    Integer hasPermissionAsAdminForCompliance(@Param("complianceId") Long complianceId, @Param("userId") Long userId);

    @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM compliance_request cr
                JOIN user u ON cr.requester_id = u.user_id
                JOIN clients c ON u.client_id = c.client_id
                JOIN company com ON c.company_id = com.company_id
                WHERE cr.id = :complianceId
                  AND u.department = (
                      SELECT department FROM user WHERE user_id = :userId
                  )
                  AND com.company_id = (
                      SELECT c2.company_id
                      FROM user u2
                      JOIN clients c2 ON u2.client_id = c2.client_id
                      WHERE u2.user_id = :userId
                  )
            )
            """, nativeQuery = true)
    Integer hasSameDepartmentAndCompany(@Param("complianceId") Long complianceId, @Param("userId") Long userId);

    boolean existsByTemplateAndRequester_Client_Company(Template template, Company company);

    boolean existsByTemplateAndRequester_Department(Template template, String department);

    boolean existsByTemplateIdAndId(Integer templateId, Long complianceId);

    @Query("""
                SELECT cr FROM ComplianceRequest cr
                JOIN FETCH cr.requester r
                JOIN FETCH r.client c
                JOIN FETCH c.company comp
                JOIN FETCH cr.template t
                LEFT JOIN FETCH cr.generalManager gm
                WHERE cr.id = :complianceId
            """)
    Optional<ComplianceRequest> findWithDetailsById(@Param("complianceId") Long complianceId);

}
