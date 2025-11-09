package com.kybodts.kybodts.service.compliance.templateBuilder;

import com.kybodts.kybodts.dto.compliance.ComplianceDetailResponseDto;
import com.kybodts.kybodts.dto.compliance.FirstLevelDto;
import com.kybodts.kybodts.dto.compliance.TemplateTreeResponseDto;
import java.util.List;

public interface TemplateBuilderInterface extends TemplateBaseInterface {

    ComplianceDetailResponseDto buildDetail(Integer templateId, Integer firstLevelId);

    TemplateTreeResponseDto buildAll(Integer templateId);

    List<FirstLevelDto> getFirstLevelList(Integer templateId);
}
