package com.example.test_task.service;

import com.example.test_task.Task;
import com.example.test_task.TaskPriority;
import com.example.test_task.TaskStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class TaskService {
    private static final Map<Long, Task> taskMap = Map.of(
            1L, new Task(
                    1L,
                    1L,
                    1L,
                    TaskStatus.CREATED,
                    LocalDate.now(),
                    LocalDate.now().plusDays(5),
                    TaskPriority.Low


            ),
            2L, new Task(
                    2L,
                    2L,
                    2L,
                    TaskStatus.IN_PROGRESS,
                    LocalDate.now(),
                    LocalDate.now().plusDays(10),
                    TaskPriority.Medium
            ),
            3L, new Task(
                    3L,
                    3L,
                    3L,
                    TaskStatus.DONE,
                    LocalDate.now(),
                    LocalDate.now().plusDays(20),
                    TaskPriority.High
            )
    );

    public List<Task> getAllTasks(){
        return List.of(
                new Task(
                        1L,
                        1L,
                        1L,
                        TaskStatus.CREATED,
                        LocalDate.now(),
                        LocalDate.now().plusDays(5),
                        TaskPriority.Low


                ),
                new Task(
                        2L,
                        2L,
                        2L,
                        TaskStatus.IN_PROGRESS,
                        LocalDate.now(),
                        LocalDate.now().plusDays(10),
                        TaskPriority.Medium
                ),
                 new Task(
                        3L,
                        3L,
                        3L,
                        TaskStatus.DONE,
                        LocalDate.now(),
                        LocalDate.now().plusDays(20),
                        TaskPriority.High
                )
        );
    }

    public Task getTaskById(Long id){
        return taskMap.get(id);
    }
}
