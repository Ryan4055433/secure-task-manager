package com.taskmanager.service;

import com.taskmanager.dto.TaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskStatus;
import com.taskmanager.entity.User;
import com.taskmanager.exception.TaskNotFoundException;
import com.taskmanager.exception.UnauthorizedAccessException;
import com.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    public TaskResponse createTask(TaskRequest request) {
        User owner = userService.getCurrentUser();
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.PENDING);
        task.setOwner(owner);
        Task saved = taskRepository.save(task);
        return mapToResponse(saved);
    }

    public Page<TaskResponse> getAllTasksForCurrentUser(Pageable pageable) {
        User owner = userService.getCurrentUser();
        return taskRepository.findByOwner(owner, pageable)
                .map(this::mapToResponse);
    }

    public TaskResponse getTaskById(Long id) {
        Task task = getTaskForCurrentUserOrThrow(id);
        return mapToResponse(task);
    }

    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = getTaskForCurrentUserOrThrow(id);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        Task saved = taskRepository.save(task);
        return mapToResponse(saved);
    }

    public void deleteTask(Long id) {
        Task task = getTaskForCurrentUserOrThrow(id);
        taskRepository.delete(task);
    }

    private Task getTaskForCurrentUserOrThrow(Long id) {
        User owner = userService.getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));
        if (!task.getOwner().getId().equals(owner.getId())) {
            throw new UnauthorizedAccessException("You do not have access to this task");
        }
        return task;
    }

    private TaskResponse mapToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
