package com.example.test_task;

import lombok.Data;

import java.time.LocalDate;
@Data
public class Task {
    private Long id;
    private Long creatorId;
    private Long assignedUserId;
    private TaskStatus taskStatus;
    private LocalDate createDateTime;
    private LocalDate deadLineDate;
    private TaskPriority priority;

    public Task(Long id, Long creatorId, Long assignedUserId, TaskStatus taskStatus, LocalDate createDateTime, LocalDate deadLineDate, TaskPriority priority) {
        this.priority = priority;
        this.deadLineDate = deadLineDate;
        this.taskStatus = taskStatus;
        this.createDateTime = createDateTime;
        this.assignedUserId = assignedUserId;
        this.creatorId = creatorId;
        this.id = id;
    }
}

