package com.example.test_task.controller;

import com.example.test_task.Task;
import com.example.test_task.service.TaskService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final  TaskService taskService;
    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping()
    public ResponseEntity<List<Task>> getAllTasks(){
        log.info("The method 'getAllTasks' started");
        List<Task> tasks = taskService.getAllTasks();
        log.info("The method 'getAllTasks' finished successfully");
        return ResponseEntity.status(HttpStatus.OK)
                .body(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id){
        log.info("The method 'getTaskById' started. id = {}", id);
        try{
            Task task = taskService.getTaskById(id);
            log.info("The method 'getTaskById' finished successfully. id = {}", id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(task);
        }catch(NoSuchElementException e){
            log.info("The method 'getTaskById' finished unsuccessfully. id = {} is not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }

    @PostMapping()
    public ResponseEntity<Task> createTask(@RequestBody Task taskToCreate){
        log.info("The method 'createTask' started");
        try{
            var newTask = taskService.createTask(taskToCreate);
            log.info("The method 'createTask' finished successfully");
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(newTask);
        }catch(IllegalArgumentException | IllegalStateException e){
            log.info("The method 'createTask' finished unsuccessfully");
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody Task taskToUpdate){
        log.info("The method 'updateTask' started. id = {}", id);
        try{
            var updatedTask = taskService.updateTask(id,taskToUpdate);
            log.info("The method 'updateTask' finished successfully. id = {}", id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(updatedTask);
        }catch(NoSuchElementException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id){
        log.info("The method 'deleteTask' started. id = {}", id);
        try{
            taskService.deleteTask(id);
            log.info("The method 'deleteTask' finished successfully. id = {}", id);
            return ResponseEntity.status(HttpStatus.OK)
                    .build();
        }catch(NoSuchElementException e){
            log.info("The method 'deleteTask' finished unsuccessfully. id = {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }

    @PostMapping("/{id}/in_progress")
    public ResponseEntity<Task> in_progressTask(@PathVariable Long id){
        log.info("The method 'in_progressTask' started. id = {}", id);
        try{
            var task = taskService.in_progress(id);
            log.info("The method 'in_progressTask' finished successfully. id = {}", id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(task);
        }catch(NoSuchElementException | IllegalStateException e){
            log.info("The method 'in_progressTask' finished unsuccessfully. id = {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }
}
