package com.example.test_task.service;

import com.example.test_task.*;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository repository;

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> getAllTasks(){
        List<TaskEntity> allEntities = repository.findAll();
        return allEntities.stream()
                .map(this :: toDomainTask)
                .toList();
    }

    public Task getTaskById(Long id){
        TaskEntity taskEntity = repository.findById(id)
                .orElseThrow(()-> new EntityNotFoundException("Not found id: " + id));
        return toDomainTask(taskEntity);
    }

    public Task createTask(Task taskToCreate){
        if(taskToCreate.getId() != null){
            throw new IllegalArgumentException("Id must be empty");
        }
        if (taskToCreate.getStatus() != null){
            throw new IllegalStateException("Status must be empty");
        }

        var entityToSave = new TaskEntity(
                null,
                taskToCreate.getCreatorId(),
                taskToCreate.getAssignedUserId(),
                TaskStatus.CREATED,
                taskToCreate.getCreateDateTime(),
                taskToCreate.getDeadLineDate(),
                taskToCreate.getPriority()
        );

        var savedEntity = repository.save(entityToSave);
        return toDomainTask(savedEntity);
    }

    public Task updateTask(Long id, Task taskToUpdate) {
        var taskEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found id: " + id));

        if(taskEntity.getTaskStatus() != TaskStatus.CREATED){
            throw new EntityNotFoundException("Cannot modify because of status: " + taskEntity.getTaskStatus());
        }

        var taskToSave = new TaskEntity(
                taskEntity.getId(),
                taskToUpdate.getCreatorId(),
                taskToUpdate.getAssignedUserId(),
                taskToUpdate.getStatus(),
                taskToUpdate.getCreateDateTime(),
                taskToUpdate.getDeadLineDate(),
                taskToUpdate.getPriority()
        );

        var updatedTask = repository.save(taskToSave);

        return toDomainTask(updatedTask);
    }

    @Transactional
    public void doneTask(Long id){
        if(!repository.existsById(id)){
            throw new EntityNotFoundException("Not found id: " + id);
        }

        repository.setStatus(id, TaskStatus.DONE);
        log.info("Successfully done task: id = {}", id);
    }

    public Task in_progress(Long id){
        var taskEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found id: " + id));


        if(taskEntity.getAssignedUserId() == null){
            throw new EntityNotFoundException("assinedUserId is not found");
        }

        if(taskEntity.getTaskStatus() !=TaskStatus.CREATED){
            throw new EntityNotFoundException("Task status must be 'CREATED'. Status is: " + taskEntity.getTaskStatus());
        }

        var isConflict = isTaskConflict(taskEntity);

        if(isConflict){
            throw new IllegalStateException("Cannot modify status due to conflict");
        }

        taskEntity.setTaskStatus(TaskStatus.IN_PROGRESS);
        var inProgessTask = repository.save(taskEntity);

        return toDomainTask(inProgessTask);
    }

    private boolean isTaskConflict(TaskEntity task){
        var allTasks = repository.findAll();
        var activeTaskCount = 0;

        for(TaskEntity existingTask: allTasks){
            if(task.getId().equals(existingTask.getId())){
                continue;
            }
            if(!task.getAssignedUserId().equals(existingTask.getAssignedUserId())){
                continue;
            }

            if(!existingTask.getTaskStatus().equals(TaskStatus.IN_PROGRESS)){
                continue;
            }

            activeTaskCount++;

            if(activeTaskCount >= 5){
                return  true;
            }

            if(task.getCreateDateTime().isBefore(existingTask.getDeadLineDate())
                && (existingTask.getCreateDateTime().isBefore(task.getDeadLineDate()))){
                return true;
            }
        }
        return false;
    }

    private Task toDomainTask(TaskEntity taskEntity){
        return new Task(
                taskEntity.getId(),
                taskEntity.getCreatorId(),
                taskEntity.getAssignedUserId(),
                taskEntity.getTaskStatus(),
                taskEntity.getCreateDateTime(),
                taskEntity.getDeadLineDate(),
                taskEntity.getPriority()
        );
    }
}
