package com.kybodts.kybodts.service.compliance;

import com.kybodts.kybodts.dto.compliance.ComplianceDetailResponseDto;
import com.kybodts.kybodts.dto.compliance.TemplateTreeResponseDto;
import com.kybodts.kybodts.service.compliance.templateBuilder.ComplianceDetailFillerInterface;
import com.kybodts.kybodts.service.compliance.templateBuilder.TemplateBuilderInterface;
import com.kybodts.kybodts.service.compliance.templateBuilder.TemplateStrategyProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceDetailContentService {

    private final ComplianceValidationHelper validationHelper;
    private final TemplateStrategyProvider templateStrategyProvider;

    @Transactional(readOnly = true)
    public ComplianceDetailResponseDto getClientComplianceDetail(Integer templateId, Long complianceId,
            Integer firstLevelId) {
        validationHelper.validateTemplateRequestMatch(templateId, complianceId);
        validationHelper.checkUserBelongsToSameDepartmentAndCompany(complianceId);
        ComplianceDetailResponseDto justTreeDto = getTree(templateId, firstLevelId);
        ComplianceDetailResponseDto filledDto = fillTree(templateId, complianceId, justTreeDto, true);
        return filledDto;
    }

    @Transactional(readOnly = true)
    public ComplianceDetailResponseDto getAdminComplianceDetail(Integer templateId, Long complianceId,
            Integer firstLevelId) {
        validationHelper.validateTemplateRequestMatch(templateId, complianceId);
        validationHelper.checkAdminRole(complianceId);
        ComplianceDetailResponseDto justTreeDto = getTree(templateId, firstLevelId);
        ComplianceDetailResponseDto filledDto = fillTree(templateId, complianceId, justTreeDto, false);
        return filledDto;
    }

    // 정적(템플릿) 데이터로 ComplianceDetailResponseDto 초기 세팅 (불완전 상태)
    public ComplianceDetailResponseDto getTree(Integer templateId, Integer firstLevelId) {
        TemplateBuilderInterface treeBuilder = templateStrategyProvider.getTreeBuilder(templateId);
        ComplianceDetailResponseDto justTreeDto = treeBuilder.buildDetail(templateId, firstLevelId);
        return justTreeDto;
    }

    // getTree한 ComplianceDetailResponseDto에 동적 데이터 채우기 (완전 상태)
    public ComplianceDetailResponseDto fillTree(Integer templateId, Long complianceId,
            ComplianceDetailResponseDto detailDto, boolean isUser) {
        ComplianceDetailFillerInterface treeFiller = templateStrategyProvider.getTreeFiller(templateId);
        ComplianceDetailResponseDto filledDto = treeFiller.fill(complianceId, detailDto, isUser);
        return filledDto;
    }

    // 사용자 컴플라이언스 인증 신청
    @Transactional(readOnly = true)
    public TemplateTreeResponseDto getComplianceCertification(Integer templateId) {
        TemplateBuilderInterface treeBuilder = templateStrategyProvider.getTreeBuilder(templateId);
        TemplateTreeResponseDto response = treeBuilder.buildAll(templateId);
        return response;
    }
}
