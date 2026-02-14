package br.com.roselabs.todo_api.service;

import br.com.roselabs.todo_api.dto.BoardRequest;
import br.com.roselabs.todo_api.dto.BoardResponse;
import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.entity.Board;
import br.com.roselabs.todo_api.exception.ResourceNotFoundException;
import br.com.roselabs.todo_api.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardRepository boardRepository;

    @Transactional(readOnly = true)
    public List<BoardResponse> findAll() {
        return boardRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BoardResponse create(BoardRequest request) {
        Board board = Board.builder()
                .id(UUID.randomUUID().toString())
                .name(request.getName())
                .build();

        Board savedBoard = boardRepository.save(board);
        return toResponse(savedBoard);
    }

    @Transactional
    public BoardResponse update(String id, BoardRequest request) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Board", id));

        board.setName(request.getName());
        Board updatedBoard = boardRepository.save(board);
        return toResponse(updatedBoard);
    }

    @Transactional
    public DeleteResponse delete(String id) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Board", id));

        boardRepository.delete(board);
        return DeleteResponse.ok();
    }

    public Board findEntityById(String id) {
        return boardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Board", id));
    }

    private BoardResponse toResponse(Board board) {
        return BoardResponse.builder()
                .id(board.getId())
                .name(board.getName())
                .build();
    }
}

