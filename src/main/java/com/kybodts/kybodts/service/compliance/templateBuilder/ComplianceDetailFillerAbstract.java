package com.kybodts.kybodts.service.compliance.templateBuilder;

import com.kybodts.kybodts.common.utils.ParseDateTime;
import com.kybodts.kybodts.dto.compliance.AttachmentDto;
import com.kybodts.kybodts.dto.compliance.ComplianceDetailResponseDto;
import com.kybodts.kybodts.dto.compliance.FourthLevelDto;
import com.kybodts.kybodts.dto.compliance.SecondLevelDto;
import com.kybodts.kybodts.dto.compliance.TaskManagerDto;
import com.kybodts.kybodts.dto.compliance.ThirdLevelDto;
import com.kybodts.kybodts.entity.compliance.AssignWork;
import com.kybodts.kybodts.entity.compliance.ComplianceAttachment;
import com.kybodts.kybodts.entity.compliance.ComplianceResponse;
import com.kybodts.kybodts.entity.compliance.ManagerAssignment;
import com.kybodts.kybodts.exception.CustomException;
import com.kybodts.kybodts.exception.ErrorCode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public abstract class ComplianceDetailFillerAbstract implements ComplianceDetailFillerInterface {

    private static final int MAX_MANAGER_COUNT = 3;

    // === 외부 노출 템플릿 메서드 ===
    @Override
    public final ComplianceDetailResponseDto fill(Long complianceId, ComplianceDetailResponseDto detailDto,
            boolean isUser) {
        Map<Integer, AssignWork> assignWorkMap = makeAssignWorkMap(complianceId);
        Map<Integer, List<ManagerAssignment>> managerAssignmentMap = makeManagerAssignmentMap(complianceId);
        Map<Integer, ComplianceResponse> complianceResponseMap = makeComplianceResponseMap(complianceId);

        fillUserInputData(detailDto, assignWorkMap, managerAssignmentMap, complianceResponseMap, isUser);
        return detailDto;
    }


    // === 내부 호출 공통 로직 ===
    private void fillUserInputData(
            ComplianceDetailResponseDto detailDto,
            Map<Integer, AssignWork> assignWorkMap,
            Map<Integer, List<ManagerAssignment>> managerAssignmentMap,
            Map<Integer, ComplianceResponse> complianceResponseMap,
            boolean isNotShowTaskManager
    ) {
        for (SecondLevelDto second : detailDto.getChildrenData()) {
            fillAssignWork(second, assignWorkMap);
            fillTaskManagers(second, managerAssignmentMap, isNotShowTaskManager);
            fillResponseTree(second, complianceResponseMap);
        }
    }

    private void fillAssignWork(SecondLevelDto second, Map<Integer, AssignWork> assignWorkMap) {
        AssignWork aw = Optional.ofNullable(assignWorkMap.get(second.getFieldId()))
                .orElseThrow(() -> new CustomException(ErrorCode.MISSING_COMPLIANCE_DATA));
        second.changeProjectEndDate(Optional.ofNullable(aw.getDeadline())
                .map(ParseDateTime::dateFormat)
                .orElse(null));
        second.changeIsDone(aw.getIsDone());
    }

    private void fillTaskManagers(SecondLevelDto second, Map<Integer, List<ManagerAssignment>> map,
            boolean isNotShowTaskManager) {
        if (isNotShowTaskManager) {
            second.changeTaskManagers(null);
            return;
        }

        List<ManagerAssignment> mas = map.getOrDefault(second.getFieldId(), List.of());
        List<TaskManagerDto> taskManagers = new ArrayList<>(Collections.nCopies(MAX_MANAGER_COUNT, null));
        for (ManagerAssignment ma : mas) {
            int index = ma.getManagerNumber()
                    .intValue() - 1;
            if (index >= 0 && index < MAX_MANAGER_COUNT) {
                taskManagers.set(index, TaskManagerDto.from(ma));
            }
        }
        second.changeTaskManagers(taskManagers);
    }

    private void fillResponseTree(SecondLevelDto second, Map<Integer, ComplianceResponse> map) {
        for (ThirdLevelDto third : second.getControlItems()) {
            for (FourthLevelDto fourth : third.getDetails()) {
                ComplianceResponse response = Optional.ofNullable(map.get(fourth.getQuestionId()))
                        .orElseThrow(() -> new CustomException(ErrorCode.MISSING_COMPLIANCE_DATA));
                fourth.changeResponseId(response.getId());
                fourth.changeAnswer(response.getAnswer());
                List<AttachmentDto> attachments = response.getFiles()
                        .stream()
                        .sorted(Comparator.comparing(ComplianceAttachment::getId))
                        .map(AttachmentDto::from)
                        .collect(Collectors.toList());
                fourth.changeAttachments(attachments);
            }
        }
    }


    // === 공통 유틸리티 ===
    void checkIsEmpty(List<?> list) {
        if (list.isEmpty()) {
            throw new CustomException(ErrorCode.ENTITY_NOT_FOUND);
        }
    }


    // === 구현체에게 위임할 추상 메서드들 ===
    protected abstract Map<Integer, AssignWork> makeAssignWorkMap(Long complianceId);

    protected abstract Map<Integer, List<ManagerAssignment>> makeManagerAssignmentMap(Long complianceId);

    protected abstract Map<Integer, ComplianceResponse> makeComplianceResponseMap(Long complianceId);
}
