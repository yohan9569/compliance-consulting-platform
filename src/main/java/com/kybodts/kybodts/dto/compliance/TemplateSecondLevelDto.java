package com.kybodts.kybodts.dto.compliance;

import com.kybodts.kybodts.entity.compliance.IsmsPSecondLevel;
import com.kybodts.kybodts.entity.compliance.Iso27001SecondLevel;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TemplateSecondLevelDto {

    Integer fieldId;
    String fieldName;
    List<TemplateThirdLevelDto> children;

    public static TemplateSecondLevelDto from(Iso27001SecondLevel second) {
        List<TemplateThirdLevelDto> children = second.getIso27001ThirdLevels()
                .stream()
                .map(TemplateThirdLevelDto::from)
                .toList();

        return new TemplateSecondLevelDto(
                second.getId(),
                second.getNumber() + " " + second.getContent(),
                children
        );
    }

    public static TemplateSecondLevelDto from(IsmsPSecondLevel second) {
        List<TemplateThirdLevelDto> children = second.getIsmsPThirdLevels()
                .stream()
                .map(TemplateThirdLevelDto::from)
                .toList();

        return new TemplateSecondLevelDto(
                second.getId(),
                second.getNumber() + " " + second.getContent(),
                children
        );
    }
}

