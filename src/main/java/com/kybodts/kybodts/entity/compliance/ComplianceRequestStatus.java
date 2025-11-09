package com.kybodts.kybodts.entity.compliance;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ComplianceRequestStatus {
    APPLIED("applied", "신청"),
    PROGRESS("progress", "진행중"),
    COMPLETED("completed", "진행완료");

    @JsonValue
    private final String status;
    private final String description;

    @JsonCreator
    public static ComplianceRequestStatus deserialize(String requestStatus) {
        for (ComplianceRequestStatus each : ComplianceRequestStatus.values()) {
            if (each.getStatus()
                    .equals(requestStatus)) {
                return each;
            }
        }
        throw new RuntimeException("ComplianceRequestStatus 내 해당하는 Enum 이 존재하지 않습니다. status : " + requestStatus);
    }

    public static boolean equalsAppliedStatus(ComplianceRequestStatus status) {
        return status.getStatus()
                .equals("applied");
    }
}
