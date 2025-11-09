package com.kybodts.kybodts.dto.compliance;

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
public class TemplateTreeResponseDto {

    List<TemplateFirstLevelDto> firstLevelDtos;

    public static TemplateTreeResponseDto of(List<TemplateFirstLevelDto> firstLevelDtos) {
        return new TemplateTreeResponseDto(firstLevelDtos);
    }
}
