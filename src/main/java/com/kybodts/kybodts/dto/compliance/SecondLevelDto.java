package com.kybodts.kybodts.dto.compliance;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.kybodts.kybodts.entity.compliance.IsmsPSecondLevel;
import com.kybodts.kybodts.entity.compliance.Iso27001SecondLevel;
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
public class SecondLevelDto {

    Integer fieldId;
    String fieldName;
    String projectEndDate;
    Boolean isDone;
    @JsonInclude(Include.NON_NULL)
    List<TaskManagerDto> taskManagers;
    List<ThirdLevelDto> controlItems;

    public static SecondLevelDto from(Iso27001SecondLevel second) {
        List<ThirdLevelDto> thirdLevelDtos = second.getIso27001ThirdLevels()
                .stream()
                .map(ThirdLevelDto::from)
                .toList();

        return new SecondLevelDto(
                second.getId(),
                second.getNumber() + " " + second.getContent(),
                null,        // projectEndDate
                false,       // isDone
                List.of(),   // taskManagers
                thirdLevelDtos
        );
    }

    public static SecondLevelDto from(IsmsPSecondLevel second) {
        List<ThirdLevelDto> thirdLevelDtos = second.getIsmsPThirdLevels()
                .stream()
                .map(ThirdLevelDto::from)
                .toList();

        return new SecondLevelDto(
                second.getId(),
                second.getNumber() + " " + second.getContent(),
                null,   // projectEndDate 초기값
                false,  // isDone 초기값
                List.of(), // taskManagers 초기값
                thirdLevelDtos
        );
    }

    public void changeProjectEndDate(String projectEndDate) {
        this.projectEndDate = projectEndDate;
    }

    public void changeIsDone(Boolean isDone) {
        this.isDone = isDone;
    }

    public void changeTaskManagers(List<TaskManagerDto> taskManagers) {
        this.taskManagers = taskManagers;
    }
}

