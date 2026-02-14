package br.com.roselabs.todo_api.controller;

import br.com.roselabs.todo_api.dto.ColumnRequest;
import br.com.roselabs.todo_api.dto.ColumnResponse;
import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.service.ColumnService;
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
@RequestMapping("/api/v1/column")
@RequiredArgsConstructor
public class ColumnController {

    private final ColumnService columnService;

    @GetMapping("/from/{boardId}")
    public ResponseEntity<List<ColumnResponse>> findByBoardId(@PathVariable String boardId) {
        return ResponseEntity.ok(columnService.findByBoardId(boardId));
    }

    @PostMapping
    public ResponseEntity<ColumnResponse> create(@Valid @RequestBody ColumnRequest request) {
        return ResponseEntity.ok(columnService.create(request));
    }

    @PutMapping("/{columnId}")
    public ResponseEntity<ColumnResponse> update(
            @PathVariable String columnId,
            @Valid @RequestBody ColumnRequest request) {
        return ResponseEntity.ok(columnService.update(columnId, request));
    }

    @DeleteMapping("/{columnId}")
    public ResponseEntity<DeleteResponse> delete(@PathVariable String columnId) {
        return ResponseEntity.ok(columnService.delete(columnId));
    }
}

