package com.kybodts.kybodts.service.compliance.templateBuilder;

import com.kybodts.kybodts.exception.CustomException;
import com.kybodts.kybodts.exception.ErrorCode;
import java.util.Arrays;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum TemplateType {
    ISO_27001(1, "iso27001TemplateNumber"),
    ISMS_P(2, "ismsPTemplateNumber");

    private final Integer templateId;
    private final String desc;

    public static TemplateType fromId(Integer id) {
        return Arrays.stream(values())
                .filter(t -> t.templateId.equals(id))
                .findFirst()
                .orElseThrow(() -> new CustomException(ErrorCode.INVALID_INPUT_VALUE));
    }
}
