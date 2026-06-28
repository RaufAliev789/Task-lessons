package com.example.test_task.service;

import com.example.test_task.Task;
import com.example.test_task.TaskPriority;
import com.example.test_task.TaskStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {
    private final Map<Long, Task> taskMap;
    private final AtomicLong idCounter;

    public TaskService() {
        idCounter = new AtomicLong();
        taskMap = new HashMap<>();
    }

    public List<Task> getAllTasks(){
        return taskMap.values().stream().toList();
    }

    public Task getTaskById(Long id){
        if(!taskMap.containsKey(id)){
            throw new NoSuchElementException("Not found id");
        }
        return taskMap.get(id);
    }

    public Task createTask(Task taskToCreate){
        if(taskToCreate.getId() != null){
            throw new IllegalArgumentException("Id must be empty");
        }
        if (taskToCreate.getTaskStatus() != null){
            throw new IllegalStateException("Status must be empty");
        }

        var createdTask = new Task(
                idCounter.incrementAndGet(),
                taskToCreate.getCreatorId(),
                taskToCreate.getAssignedUserId(),
                TaskStatus.CREATED,
                taskToCreate.getCreateDateTime(),
                taskToCreate.getDeadLineDate(),
                taskToCreate.getPriority()
        );

        taskMap.put(createdTask.getId(), createdTask);
        return createdTask;
    }

    public Task updateTask(Long id, Task taskToUpdate) {
        if (!taskMap.containsKey(id)){
            throw new NoSuchElementException("Not found id");
        }

        var task = taskMap.get(id);

        var updatedTask = new Task(
                task.getId(),
                taskToUpdate.getCreatorId(),
                taskToUpdate.getAssignedUserId(),
                taskToUpdate.getTaskStatus(),
                taskToUpdate.getCreateDateTime(),
                taskToUpdate.getDeadLineDate(),
                taskToUpdate.getPriority()
        );

        taskMap.put(task.getId(), updatedTask);
        return updatedTask;
    }

    public void deleteTask(Long id){
        if (!taskMap.containsKey(id)){
            throw new NoSuchElementException("Not found id");
        }
        taskMap.remove(id);
    }

    public Task in_progress(Long id){
        if(!taskMap.containsKey(id)){
            throw new NoSuchElementException("Not found id");
        }

        var task = taskMap.get(id);
        var isConflict = isTaskConflict(task);

        if(isConflict){
            throw new IllegalStateException("Cannot modify status due to conflict");
        }

        var in_progressTask = new Task(
                task.getId(),
                task.getCreatorId(),
                task.getAssignedUserId(),
                TaskStatus.IN_PROGRESS,
                task.getCreateDateTime(),
                task.getDeadLineDate(),
                task.getPriority()
        );

        taskMap.put(task.getId(), in_progressTask);
        return in_progressTask;
    }

    private boolean isTaskConflict(Task task){
        for(Task existingTask: taskMap.values()){
            if(task.getId().equals(existingTask.getId())){
                continue;
            }
            if(!task.getAssignedUserId().equals(existingTask.getAssignedUserId())){
                continue;
            }

            if(task.getCreateDateTime().isBefore(existingTask.getDeadLineDate())
                && (existingTask.getCreateDateTime().isBefore(task.getDeadLineDate()))){
                return true;
            }
        }
        return false;
    }
}
