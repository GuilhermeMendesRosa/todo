package br.com.roselabs.todo_api.service;

import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.dto.TaskRequest;
import br.com.roselabs.todo_api.dto.TaskResponse;
import br.com.roselabs.todo_api.entity.KanbanColumn;
import br.com.roselabs.todo_api.entity.Task;
import br.com.roselabs.todo_api.exception.ResourceNotFoundException;
import br.com.roselabs.todo_api.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ColumnService columnService;

    @Transactional(readOnly = true)
    public List<TaskResponse> findByColumnId(String columnId) {
        return taskRepository.findByColumnIdOrderByPositionAsc(columnId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TaskResponse create(String columnId, TaskRequest request) {
        KanbanColumn column = columnService.findEntityById(columnId);

        Task task = Task.builder()
                .id(UUID.randomUUID().toString())
                .name(request.getName())
                .position(request.getPosition())
                .createdAt(request.getCreatedAt() != null ? request.getCreatedAt() : Instant.now())
                .dueDate(request.getDueDate())
                .completed(request.getCompleted() != null ? request.getCompleted() : false)
                .tags(request.getTags() != null ? new ArrayList<>(request.getTags()) : new ArrayList<>())
                .column(column)
                .build();

        Task savedTask = taskRepository.save(task);
        return toResponse(savedTask);
    }

    @Transactional
    public TaskResponse update(String id, TaskRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));

        KanbanColumn column = columnService.findEntityById(request.getColumnId());

        task.setName(request.getName());
        task.setPosition(request.getPosition());
        task.setCreatedAt(request.getCreatedAt() != null ? request.getCreatedAt() : task.getCreatedAt());
        task.setDueDate(request.getDueDate());
        task.setCompleted(request.getCompleted());
        task.setTags(request.getTags() != null ? new ArrayList<>(request.getTags()) : new ArrayList<>());
        task.setColumn(column);

        Task updatedTask = taskRepository.save(task);
        return toResponse(updatedTask);
    }

    @Transactional
    public DeleteResponse delete(String id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));

        taskRepository.delete(task);
        return DeleteResponse.ok();
    }

    private TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .name(task.getName())
                .position(task.getPosition())
                .createdAt(task.getCreatedAt())
                .dueDate(task.getDueDate())
                .completed(task.getCompleted())
                .tags(task.getTags())
                .columnId(task.getColumn().getId())
                .build();
    }
}

