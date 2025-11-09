package com.kybodts.kybodts.common.utils;

import com.kybodts.kybodts.dto.compliance.FirstLevelDto;
import com.kybodts.kybodts.entity.compliance.Template;
import java.util.List;

public class TemplateConverter {

    public static List<FirstLevelDto> toFirstLevelDtos(Template template) {
        return switch (template.getId()) {
            case 1 -> template.getIso27001FirstLevels()
                    .stream()
                    .map((i) -> new FirstLevelDto(i.getNumber(), i.getContent()))
                    .toList();
            case 2 -> template.getIsmsPFirstLevels()
                    .stream()
                    .map((i) -> new FirstLevelDto(i.getNumber(), i.getContent()))
                    .toList();
            default -> List.of();
        };
    }
}
