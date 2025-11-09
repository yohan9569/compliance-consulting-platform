package com.kybodts.kybodts.service.compliance.templateBuilder;

import com.kybodts.kybodts.dto.compliance.ComplianceDetailResponseDto;

public interface ComplianceDetailFillerInterface extends TemplateBaseInterface {

    ComplianceDetailResponseDto fill(Long complianceId, ComplianceDetailResponseDto detailDto, boolean isUser);
}
