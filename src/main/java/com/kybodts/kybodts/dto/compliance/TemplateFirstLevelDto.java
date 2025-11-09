package com.kybodts.kybodts.dto.compliance;

import com.kybodts.kybodts.entity.compliance.IsmsPFirstLevel;
import com.kybodts.kybodts.entity.compliance.Iso27001FirstLevel;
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
public class TemplateFirstLevelDto {

    Integer id;
    String content;
    List<TemplateSecondLevelDto> children;

    public static TemplateFirstLevelDto from(Iso27001FirstLevel first) {
        List<TemplateSecondLevelDto> children = first.getIso27001SecondLevels()
                .stream()
                .map(TemplateSecondLevelDto::from)
                .toList();

        return new TemplateFirstLevelDto(
                first.getId(),
                first.getNumber() + " " + first.getContent(),
                children
        );
    }

    public static TemplateFirstLevelDto from(IsmsPFirstLevel first) {
        List<TemplateSecondLevelDto> children = first.getIsmsPSecondLevels()
                .stream()
                .map(TemplateSecondLevelDto::from)
                .toList();

        return new TemplateFirstLevelDto(
                first.getId(),
                first.getNumber() + " " + first.getContent(),
                children
        );
    }
}

