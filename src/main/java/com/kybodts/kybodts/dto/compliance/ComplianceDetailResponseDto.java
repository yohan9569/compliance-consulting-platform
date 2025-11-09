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
public class ComplianceDetailResponseDto {

    Integer areaId;
    String areaName;
    List<SecondLevelDto> childrenData;

    public static ComplianceDetailResponseDto from(Iso27001FirstLevel first) {
        List<SecondLevelDto> secondLevelDtos = first.getIso27001SecondLevels()
                .stream()
                .map(SecondLevelDto::from)
                .toList();

        return new ComplianceDetailResponseDto(
                first.getId(),
                first.getContent(),
                secondLevelDtos
        );
    }

    public static ComplianceDetailResponseDto from(IsmsPFirstLevel first) {
        List<SecondLevelDto> thirdLevelDtos = first.getIsmsPSecondLevels()
                .stream()
                .map(SecondLevelDto::from)
                .toList();

        return new ComplianceDetailResponseDto(
                first.getId(),
                first.getContent(),
                thirdLevelDtos
        );
    }
}
