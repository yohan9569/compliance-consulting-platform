package com.kybodts.kybodts.dto.compliance;

import lombok.Getter;

@Getter
public class TaskCountDto {

    private final Long complianceId;
    private final Integer completedCount;
    private final Integer incompleteCount;
    private final Double progress;
    private final Integer totalTask;


    public TaskCountDto(Long complianceId, Long completedCount, Long incompleteCount) {
        this.complianceId = complianceId;
        this.completedCount = completedCount.intValue();
        this.incompleteCount = incompleteCount.intValue();
        this.progress = calculateProgress(this.completedCount, this.incompleteCount);
        this.totalTask = this.completedCount + this.incompleteCount;
    }

    // 진행률 계산
    private double calculateProgress(Integer completedTask, Integer incompleteTask) {
        double progress = ((double) completedTask / (completedTask + incompleteTask)) * 100;

        return Math.round(progress * 100) / 100.0;
    }
}
