/*
 * [설계 포인트] 전략 패턴 (Strategy Pattern)
 *
 * 템플릿 종류(ISMS-P, ISO27001 등)에 따라 다른 템플릿 생성/조회 로직을
 * 처리하기 위해 전략 패턴을 적용했습니다.
 *
 * 이 클래스는 템플릿 타입에 맞는 전략(Builder/Filler)을 선택하고 제공하는 역할을 합니다.
 * 새로운 템플릿이 추가될 경우, 해당 템플릿에 맞는 전략 클래스만 새로 구현하면 되므로
 * 기존 코드의 변경 없이 기능을 확장(Open-Closed Principle)할 수 있습니다.
 */
package com.kybodts.kybodts.service.compliance.templateBuilder;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TemplateStrategyProvider {

    private final List<TemplateBuilderInterface> treeBuilders;
    private final List<ComplianceDetailFillerInterface> treeFillers;

    private final Map<TemplateType, TemplateBuilderInterface> treeBuildersMap = new HashMap<>();
    private final Map<TemplateType, ComplianceDetailFillerInterface> treeFillersMap = new HashMap<>();

    @PostConstruct
    public void init() {
        for (TemplateBuilderInterface builder : treeBuilders) {
            treeBuildersMap.put(builder.getTemplateType(), builder);
        }
        for (ComplianceDetailFillerInterface filler : treeFillers) {
            treeFillersMap.put(filler.getTemplateType(), filler);
        }
    }

    public TemplateBuilderInterface getTreeBuilder(Integer templateId) {
        TemplateType type = TemplateType.fromId(templateId);
        return treeBuildersMap.get(type);
    }

    public ComplianceDetailFillerInterface getTreeFiller(Integer templateId) {
        TemplateType type = TemplateType.fromId(templateId);
        return treeFillersMap.get(type);
    }
}
