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
public class TemplateThirdLevelDto {

    Integer controlItemId;
    String controlItemName;
    String controlItemDescription;
    List<TemplateForthLevelDto> children;

    public static TemplateThirdLevelDto from(Iso27001ThirdLevel third) {
        List<TemplateForthLevelDto> children = third.getIso27001FourthLevels()
                .stream()
                .map(TemplateForthLevelDto::from)
                .toList();

        return new TemplateThirdLevelDto(
                third.getId(),
                third.getNumber() + " " + third.getControlNumber() + " " + third.getControlItems(),
                third.getControlContents(),
                children
        );
    }

    public static TemplateThirdLevelDto from(IsmsPThirdLevel third) {
        List<TemplateForthLevelDto> children = third.getIsmsPFourthLevels()
                .stream()
                .map(TemplateForthLevelDto::from)
                .toList();

        return new TemplateThirdLevelDto(
                third.getId(),
                third.getNumber() + " " + third.getContent(),
                third.getDetails(),
                children
        );
    }
}
