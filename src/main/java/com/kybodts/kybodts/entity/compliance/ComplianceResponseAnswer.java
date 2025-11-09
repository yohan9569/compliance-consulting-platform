package com.kybodts.kybodts.entity.compliance;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ComplianceResponseAnswer {
    UNSELECTED("UNSELECTED"),
    Y("Y"),
    N("N"),
    P("P"),
    NA("N/A");


    @JsonValue
    private final String answer;

    @JsonCreator
    public static ComplianceResponseAnswer deserialize(String requestAnswer) {
        for (ComplianceResponseAnswer each : ComplianceResponseAnswer.values()) {
            if (each.getAnswer()
                    .equals(requestAnswer)) {
                return each;
            }
        }
        throw new RuntimeException("ComplianceResponseAnswer 내 해당하는 Enum 이 존재하지 않습니다. answer : " + requestAnswer);
    }
}
