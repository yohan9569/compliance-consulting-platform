package com.kybodts.kybodts.dto.compliance;

import com.kybodts.kybodts.entity.compliance.ManagerAssignment;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskManagerDto {

    Long managerId;
    Integer managerNumber;     // ex: 1, 2, 3 → 위치 기준
    String name;               // ex: "홍길동"
    String department;         // ex: "기획팀"

    public static TaskManagerDto from(ManagerAssignment ma) {
        return new TaskManagerDto(
                ma.getManager()
                        .getId(),
                ma.getManagerNumber()
                        .intValue(),
                ma.getManager()
                        .getName(),
                ma.getManager()
                        .getDepartment()
        );
    }

}
