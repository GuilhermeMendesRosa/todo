package br.com.roselabs.todo_api.controller;

import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.dto.TaskRequest;
import br.com.roselabs.todo_api.dto.TaskResponse;
import br.com.roselabs.todo_api.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping("/from/{columnId}")
    public ResponseEntity<List<TaskResponse>> findByColumnId(@PathVariable String columnId) {
        return ResponseEntity.ok(taskService.findByColumnId(columnId));
    }

    @PostMapping("/from/{columnId}")
    public ResponseEntity<TaskResponse> create(
            @PathVariable String columnId,
            @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.create(columnId, request));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponse> update(
            @PathVariable String taskId,
            @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.update(taskId, request));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<DeleteResponse> delete(@PathVariable String taskId) {
        return ResponseEntity.ok(taskService.delete(taskId));
    }
}

