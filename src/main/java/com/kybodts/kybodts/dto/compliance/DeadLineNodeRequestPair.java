package com.kybodts.kybodts.dto.compliance;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@NoArgsConstructor // MyBatis는 이게 있어야 객체를 생성할 수 있음
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DeadLineNodeRequestPair {
    Long assignmentNodeRegistryId;
    Long complianceRequestId;
}
