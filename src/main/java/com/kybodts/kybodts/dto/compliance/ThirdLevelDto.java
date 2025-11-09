package com.kybodts.kybodts.dto.compliance;

import com.kybodts.kybodts.entity.compliance.IsmsPThirdLevel;
import com.kybodts.kybodts.entity.compliance.Iso27001ThirdLevel;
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
public class ThirdLevelDto {

    Integer controlItemId;
    String controlItemName;
    String controlItemDescription;
    List<FourthLevelDto> details;

    public static ThirdLevelDto from(Iso27001ThirdLevel third) {
        List<FourthLevelDto> fourthLevelDtos = third.getIso27001FourthLevels()
                .stream()
                .map(FourthLevelDto::from)
                .toList();

        return new ThirdLevelDto(
                third.getId(),
                third.getNumber() + " " + third.getControlNumber() + " " + third.getControlItems(),
                third.getControlContents(),
                fourthLevelDtos
        );
    }

    public static ThirdLevelDto from(IsmsPThirdLevel third) {
        List<FourthLevelDto> fourthLevelDtos = third.getIsmsPFourthLevels()
                .stream()
                .map(FourthLevelDto::from)
                .toList();

        return new ThirdLevelDto(
                third.getId(),
                third.getNumber() + " " + third.getContent(),
                third.getDetails(),
                fourthLevelDtos
        );
    }

}
