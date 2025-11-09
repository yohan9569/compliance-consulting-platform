package com.kybodts.kybodts.dto.compliance;

import com.kybodts.kybodts.common.utils.ParseDateTime;
import com.kybodts.kybodts.entity.compliance.ComplianceRequest;
import com.kybodts.kybodts.entity.compliance.ComplianceRequestStatus;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public class ComplianceDetailHeaderGetResponseDto {

    Long complianceRequestId; // 요청 아이디
    String company; // 고객사 명
    String template; // 템플릿 명
    ComplianceRequestStatus status; // 진행 상태
    Double progress; // 진행률
    Integer completedTasks; // 완료된 업무 수
    Integer incompleteTasks; // 미완료된 업무 수
    GeneralManagerDto generalManager; // 총괄 담당자
    String startDate; // 프로젝트 시작일
    String endDate; // 프로젝트 마감일
    List<FirstLevelDto> templates; // 템플릿 정보들

    public static ComplianceDetailHeaderGetResponseDto from(
            ComplianceRequest complianceRequest,
            TaskCountDto taskCountDto,
            List<FirstLevelDto> templates
    ) {
        return new ComplianceDetailHeaderGetResponseDto(
                complianceRequest.getId(),
                complianceRequest.getRequester()
                        .getClient()
                        .getCompany()
                        .getName(),
                complianceRequest.getTemplate()
                        .getTemplateName(),
                complianceRequest.getStatus(),
                taskCountDto.getProgress(),
                taskCountDto.getCompletedCount(),
                taskCountDto.getIncompleteCount(),
                GeneralManagerDto.from(complianceRequest.getGeneralManager()),
                ParseDateTime.dateFormatOrNull(complianceRequest.getStartAt()),
                ParseDateTime.dateFormatOrNull(complianceRequest.getEndAt()),
                templates
        );
    }
}
