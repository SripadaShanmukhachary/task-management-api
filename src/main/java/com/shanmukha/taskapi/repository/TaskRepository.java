package com.shanmukha.taskapi.repository;

import com.shanmukha.taskapi.entity.Task;
import com.shanmukha.taskapi.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // Spring Data JPA generates the query from the method name —
    // no SQL written here. Useful to be able to explain in interviews.
    Page<Task> findByOwner(User owner, Pageable pageable);

    Page<Task> findByOwnerAndStatus(User owner, Task.Status status, Pageable pageable);

    Page<Task> findByOwnerAndPriority(User owner, Task.Priority priority, Pageable pageable);

    Page<Task> findByOwnerAndStatusAndPriority(
            User owner, Task.Status status, Task.Priority priority, Pageable pageable);
}
