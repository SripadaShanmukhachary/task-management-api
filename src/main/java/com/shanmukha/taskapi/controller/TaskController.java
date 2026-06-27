package com.shanmukha.taskapi.controller;

import com.shanmukha.taskapi.dto.TaskRequest;
import com.shanmukha.taskapi.dto.TaskResponse;
import com.shanmukha.taskapi.entity.Task;
import com.shanmukha.taskapi.entity.User;
import com.shanmukha.taskapi.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management endpoints (requires JWT)")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request,
                                                     @AuthenticationPrincipal User owner) {
        return new ResponseEntity<>(taskService.createTask(request, owner), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single task by id")
    public ResponseEntity<TaskResponse> getTask(@PathVariable Long id,
                                                  @AuthenticationPrincipal User owner) {
        return ResponseEntity.ok(taskService.getTaskById(id, owner));
    }

    @GetMapping
    @Operation(summary = "List tasks (paginated, optionally filtered by status/priority)")
    public ResponseEntity<Page<TaskResponse>> getTasks(
            @RequestParam(required = false) Task.Status status,
            @RequestParam(required = false) Task.Priority priority,
            Pageable pageable,
            @AuthenticationPrincipal User owner) {
        return ResponseEntity.ok(taskService.getTasks(owner, status, priority, pageable));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing task")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id,
                                                     @Valid @RequestBody TaskRequest request,
                                                     @AuthenticationPrincipal User owner) {
        return ResponseEntity.ok(taskService.updateTask(id, request, owner));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id,
                                             @AuthenticationPrincipal User owner) {
        taskService.deleteTask(id, owner);
        return ResponseEntity.noContent().build();
    }
}
