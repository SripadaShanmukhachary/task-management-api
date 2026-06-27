package com.shanmukha.taskapi.service;

import com.shanmukha.taskapi.dto.TaskRequest;
import com.shanmukha.taskapi.dto.TaskResponse;
import com.shanmukha.taskapi.entity.Task;
import com.shanmukha.taskapi.entity.User;
import com.shanmukha.taskapi.exception.TaskNotFoundException;
import com.shanmukha.taskapi.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskResponse createTask(TaskRequest request, User owner) {
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus())
                .priority(request.getPriority())
                .dueDate(request.getDueDate())
                .owner(owner)
                .build();

        Task saved = taskRepository.save(task);
        return TaskResponse.fromEntity(saved);
    }

    public TaskResponse getTaskById(Long id, User owner) {
        Task task = findOwnedTaskOrThrow(id, owner);
        return TaskResponse.fromEntity(task);
    }

    public Page<TaskResponse> getTasks(User owner, Task.Status status, Task.Priority priority, Pageable pageable) {
        Page<Task> tasks;

        // Filter combinations — in a larger app this would use Specifications/Criteria
        // API instead of branching, but this is clear and fine at this scale.
        if (status != null && priority != null) {
            tasks = taskRepository.findByOwnerAndStatusAndPriority(owner, status, priority, pageable);
        } else if (status != null) {
            tasks = taskRepository.findByOwnerAndStatus(owner, status, pageable);
        } else if (priority != null) {
            tasks = taskRepository.findByOwnerAndPriority(owner, priority, pageable);
        } else {
            tasks = taskRepository.findByOwner(owner, pageable);
        }

        return tasks.map(TaskResponse::fromEntity);
    }

    public TaskResponse updateTask(Long id, TaskRequest request, User owner) {
        Task task = findOwnedTaskOrThrow(id, owner);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        Task updated = taskRepository.save(task);
        return TaskResponse.fromEntity(updated);
    }

    public void deleteTask(Long id, User owner) {
        Task task = findOwnedTaskOrThrow(id, owner);
        taskRepository.delete(task);
    }

    // Ensures a user can only access their own tasks — not just "any task by id".
    private Task findOwnedTaskOrThrow(Long id, User owner) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        if (!task.getOwner().getId().equals(owner.getId())) {
            throw new TaskNotFoundException(id); // hide existence from non-owners
        }

        return task;
    }
}
