package com.kybodts.kybodts.dto.compliance;

import com.kybodts.kybodts.entity.compliance.IsmsPFourthLevel;
import com.kybodts.kybodts.entity.compliance.Iso27001FourthLevel;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TemplateForthLevelDto {

    Integer questionId;
    String questionText;

    public static TemplateForthLevelDto from(Iso27001FourthLevel forth) {
        return new TemplateForthLevelDto(
                forth.getId(),
                forth.getContent()
        );
    }

    public static TemplateForthLevelDto from(IsmsPFourthLevel forth) {
        return new TemplateForthLevelDto(
                forth.getId(),
                forth.getContent()
        );
    }
}
