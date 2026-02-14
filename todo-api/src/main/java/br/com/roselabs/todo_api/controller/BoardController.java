package br.com.roselabs.todo_api.controller;

import br.com.roselabs.todo_api.dto.BoardRequest;
import br.com.roselabs.todo_api.dto.BoardResponse;
import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.service.BoardService;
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
@RequestMapping("/api/v1/board")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    @GetMapping
    public ResponseEntity<List<BoardResponse>> findAll() {
        return ResponseEntity.ok(boardService.findAll());
    }

    @PostMapping
    public ResponseEntity<BoardResponse> create(@Valid @RequestBody BoardRequest request) {
        return ResponseEntity.ok(boardService.create(request));
    }

    @PutMapping("/{boardId}")
    public ResponseEntity<BoardResponse> update(
            @PathVariable String boardId,
            @Valid @RequestBody BoardRequest request) {
        return ResponseEntity.ok(boardService.update(boardId, request));
    }

    @DeleteMapping("/{boardId}")
    public ResponseEntity<DeleteResponse> delete(@PathVariable String boardId) {
        return ResponseEntity.ok(boardService.delete(boardId));
    }
}

