package com.kybodts.kybodts.service.compliance.templateBuilder;

import com.kybodts.kybodts.entity.compliance.AssignWork;
import com.kybodts.kybodts.entity.compliance.ComplianceResponse;
import com.kybodts.kybodts.entity.compliance.ManagerAssignment;
import com.kybodts.kybodts.repository.AssignWorkRepository;
import com.kybodts.kybodts.repository.ComplianceResponseRepository;
import com.kybodts.kybodts.repository.ManagerAssignmentRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IsmsPComplianceDetailFiller extends ComplianceDetailFillerAbstract {

    AssignWorkRepository assignWorkRepository;
    ManagerAssignmentRepository managerAssignmentRepository;
    ComplianceResponseRepository complianceResponseRepository;

    @Override
    public TemplateType getTemplateType() {
        return TemplateType.ISMS_P;
    }

    @Override
    protected Map<Integer, AssignWork> makeAssignWorkMap(Long complianceId) {
        List<AssignWork> assignWorks = assignWorkRepository.findByComplianceIdForIsmsP(complianceId);

        checkIsEmpty(assignWorks);

        Map<Integer, AssignWork> assignWorkMap = assignWorks.stream()
                .collect(Collectors.toMap(aw -> aw.getAssignmentNodeRegistry()
                        .getIsmsPSecondLevel()
                        .getId(), Function.identity()));

        return assignWorkMap;
    }

    @Override
    protected Map<Integer, List<ManagerAssignment>> makeManagerAssignmentMap(Long complianceId) {
        List<ManagerAssignment> managerAssignments = managerAssignmentRepository
                .findByComplianceIdForIsmsP(complianceId);

        Map<Integer, List<ManagerAssignment>> managerAssignmentMap = managerAssignments.stream()
                .collect(Collectors.groupingBy(ma -> ma.getAssignmentNodeRegistry()
                        .getIsmsPSecondLevel()
                        .getId()));

        return managerAssignmentMap;
    }

    @Override
    protected Map<Integer, ComplianceResponse> makeComplianceResponseMap(Long complianceId) {
        List<ComplianceResponse> complianceResponses = complianceResponseRepository
                .findByComplianceIdForIsmsP(complianceId);

        checkIsEmpty(complianceResponses);

        Map<Integer, ComplianceResponse> complianceResponseMap = complianceResponses.stream()
                .collect(Collectors.toMap(cr -> cr.getResponseNodeRegistry()
                        .getIsmsPFourthLevel()
                        .getId(), Function.identity()));

        return complianceResponseMap;
    }
}
