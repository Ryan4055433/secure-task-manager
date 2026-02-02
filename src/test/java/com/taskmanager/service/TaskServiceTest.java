package com.taskmanager.service;

import com.taskmanager.dto.TaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskStatus;
import com.taskmanager.entity.User;
import com.taskmanager.exception.TaskNotFoundException;
import com.taskmanager.exception.UnauthorizedAccessException;
import com.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTaskDefaultsStatusWhenNull() {
        User user = new User();
        user.setId(1L);

        TaskRequest request = new TaskRequest();
        request.setTitle("Test");
        request.setDescription("Desc");

        Task saved = new Task();
        saved.setId(1L);
        saved.setTitle("Test");
        saved.setDescription("Desc");
        saved.setStatus(TaskStatus.PENDING);

        when(userService.getCurrentUser()).thenReturn(user);
        when(taskRepository.save(any(Task.class))).thenReturn(saved);

        TaskResponse response = taskService.createTask(request);

        assertEquals(TaskStatus.PENDING, response.getStatus());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void getAllTasksForCurrentUserReturnsPage() {
        User user = new User();
        user.setId(1L);

        Task task = new Task();
        task.setId(1L);
        task.setTitle("A");

        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> page = new PageImpl<>(List.of(task), pageable, 1);

        when(userService.getCurrentUser()).thenReturn(user);
        when(taskRepository.findByOwner(user, pageable)).thenReturn(page);

        Page<TaskResponse> result = taskService.getAllTasksForCurrentUser(pageable);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getTaskByIdNotFoundThrows() {
        User owner = new User();
        owner.setId(1L);

        when(userService.getCurrentUser()).thenReturn(owner);
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(99L));
    }

    @Test
    void getTaskByIdUnauthorizedThrows() {
        User owner = new User();
        owner.setId(1L);
        User other = new User();
        other.setId(2L);

        Task task = new Task();
        task.setId(1L);
        task.setOwner(other);

        when(userService.getCurrentUser()).thenReturn(owner);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        assertThrows(UnauthorizedAccessException.class, () -> taskService.getTaskById(1L));
    }

    @Test
    void updateTaskSuccess() {
        User owner = new User();
        owner.setId(1L);

        Task task = new Task();
        task.setId(1L);
        task.setOwner(owner);
        task.setTitle("Old");
        task.setStatus(TaskStatus.PENDING);

        TaskRequest request = new TaskRequest();
        request.setTitle("New");
        request.setDescription("Updated");
        request.setStatus(TaskStatus.COMPLETED);

        when(userService.getCurrentUser()).thenReturn(owner);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.updateTask(1L, request);

        assertEquals("New", response.getTitle());
        assertEquals(TaskStatus.COMPLETED, response.getStatus());
    }

    @Test
    void deleteTaskSuccess() {
        User owner = new User();
        owner.setId(1L);

        Task task = new Task();
        task.setId(1L);
        task.setOwner(owner);

        when(userService.getCurrentUser()).thenReturn(owner);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository).delete(task);
    }
}
