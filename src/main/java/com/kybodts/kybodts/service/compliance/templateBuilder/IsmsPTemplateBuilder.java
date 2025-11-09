/*
 * [성능 최적화] Redis Cache 적용
 *
 * 템플릿 데이터는 자주 변경되지 않고 반복적으로 조회되는 데이터입니다.
 * DB 부하를 줄이고 응답 속도를 향상시키기 위해 이 클래스의 모든 조회 메서드에
 * Redis 기반 캐싱을 적용했습니다.
 *
 * key에는 템플릿 ID와 depth 등을 조합하여 캐시 데이터를 고유하게 식별하도록 설계했으며,
 * 상세한 캐시 설정은 CacheConfig.java 에서 관리합니다.
 */
package com.kybodts.kybodts.service.compliance.templateBuilder;

import com.kybodts.kybodts.dto.compliance.ComplianceDetailResponseDto;
import com.kybodts.kybodts.dto.compliance.FirstLevelDto;
import com.kybodts.kybodts.dto.compliance.TemplateFirstLevelDto;
import com.kybodts.kybodts.dto.compliance.TemplateTreeResponseDto;
import com.kybodts.kybodts.entity.compliance.IsmsPFirstLevel;
import com.kybodts.kybodts.entity.compliance.Template;
import com.kybodts.kybodts.exception.CustomException;
import com.kybodts.kybodts.exception.ErrorCode;
import com.kybodts.kybodts.repository.compliance.template.IsmsPFirstLevelRepository;
import com.kybodts.kybodts.repository.compliance.template.TemplateRepository;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IsmsPTemplateBuilder implements TemplateBuilderInterface {

    TemplateRepository templateRepository;
    IsmsPFirstLevelRepository firstLevelRepository;

    @Override
    public TemplateType getTemplateType() {
        return TemplateType.ISMS_P;
    }

    @Override
    @Cacheable(value = "templateTree:isms_p:detail", key = "#templateId + ':' + #firstLevelId")
    public ComplianceDetailResponseDto buildDetail(Integer templateId, Integer firstLevelId) {
        // firstDepthId로 fetch join한 하나의 1뎁스 항목 조회
        IsmsPFirstLevel first = firstLevelRepository.findByIdWithTree(firstLevelId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        return ComplianceDetailResponseDto.from(first);
    }

    @Override
    @Cacheable(value = "templateTree:isms_p:all", key = "#templateId")
    public TemplateTreeResponseDto buildAll(Integer templateId) {
        Template template = templateRepository.findByIdWithTree(templateId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        List<TemplateFirstLevelDto> firstLevels = template.getIsmsPFirstLevels()
                .stream()
                .map(TemplateFirstLevelDto::from)
                .toList();

        TemplateTreeResponseDto responseDto = TemplateTreeResponseDto.of(firstLevels);

        return responseDto;
    }

    @Override
    @Cacheable(value = "templateTree:isms_p:firstLevelList", key = "#templateId")
    public List<FirstLevelDto> getFirstLevelList(Integer templateId) {
        Template template = templateRepository.findWithIsmsPFirstLevelsById(templateId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        List<FirstLevelDto> response = template.getIsmsPFirstLevels()
                .stream()
                .map((i) -> new FirstLevelDto(i.getNumber(), i.getContent()))
                .toList();

        return response;
    }
}
