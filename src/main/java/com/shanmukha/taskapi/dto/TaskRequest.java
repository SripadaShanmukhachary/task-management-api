package com.shanmukha.taskapi.dto;

import com.shanmukha.taskapi.entity.Task;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * What the client SENDS when creating/updating a task.
 * Kept separate from the Task entity so the API contract doesn't
 * break every time the database schema changes.
 */
@Data
public class TaskRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Status is required")
    private Task.Status status;

    @NotNull(message = "Priority is required")
    private Task.Priority priority;

    private LocalDate dueDate;
}
