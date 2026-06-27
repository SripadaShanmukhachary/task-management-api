package com.shanmukha.taskapi.service;

import com.shanmukha.taskapi.dto.TaskRequest;
import com.shanmukha.taskapi.dto.TaskResponse;
import com.shanmukha.taskapi.entity.Task;
import com.shanmukha.taskapi.entity.User;
import com.shanmukha.taskapi.exception.TaskNotFoundException;
import com.shanmukha.taskapi.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TaskService using Mockito to mock the repository layer.
 * This means these tests run without a real database — fast, isolated,
 * and they test only the service's business logic.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private User owner;
    private User otherUser;
    private Task task;

    @BeforeEach
    void setUp() {
        owner = User.builder().id(1L).username("shanmukha").role(User.Role.USER).build();
        otherUser = User.builder().id(2L).username("someoneElse").role(User.Role.USER).build();

        task = Task.builder()
                .id(100L)
                .title("Finish resume")
                .description("Polish the Java project section")
                .status(Task.Status.IN_PROGRESS)
                .priority(Task.Priority.HIGH)
                .dueDate(LocalDate.now().plusDays(2))
                .owner(owner)
                .build();
    }

    @Test
    void createTask_savesAndReturnsTask() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Finish resume");
        request.setDescription("Polish the Java project section");
        request.setStatus(Task.Status.IN_PROGRESS);
        request.setPriority(Task.Priority.HIGH);
        request.setDueDate(LocalDate.now().plusDays(2));

        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponse response = taskService.createTask(request, owner);

        assertEquals("Finish resume", response.getTitle());
        assertEquals(Task.Status.IN_PROGRESS, response.getStatus());
        assertEquals("shanmukha", response.getOwnerUsername());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void getTaskById_whenTaskExistsAndOwnedByUser_returnsTask() {
        when(taskRepository.findById(100L)).thenReturn(Optional.of(task));

        TaskResponse response = taskService.getTaskById(100L, owner);

        assertEquals(100L, response.getId());
        assertEquals("Finish resume", response.getTitle());
    }

    @Test
    void getTaskById_whenTaskDoesNotExist_throwsTaskNotFoundException() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class,
                () -> taskService.getTaskById(999L, owner));
    }

    @Test
    void getTaskById_whenTaskOwnedBySomeoneElse_throwsTaskNotFoundException() {
        // Security-relevant test: a user must not be able to fetch
        // another user's task just by guessing the id.
        when(taskRepository.findById(100L)).thenReturn(Optional.of(task));

        assertThrows(TaskNotFoundException.class,
                () -> taskService.getTaskById(100L, otherUser));
    }

    @Test
    void deleteTask_whenOwnedByUser_deletesSuccessfully() {
        when(taskRepository.findById(100L)).thenReturn(Optional.of(task));

        taskService.deleteTask(100L, owner);

        verify(taskRepository, times(1)).delete(task);
    }

    @Test
    void updateTask_whenOwnedByUser_updatesFieldsAndSaves() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Finish resume - updated");
        request.setDescription("Add tests too");
        request.setStatus(Task.Status.DONE);
        request.setPriority(Task.Priority.MEDIUM);
        request.setDueDate(LocalDate.now().plusDays(1));

        when(taskRepository.findById(100L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponse response = taskService.updateTask(100L, request, owner);

        assertEquals(Task.Status.DONE, response.getStatus());
        verify(taskRepository).save(task);
    }
}
