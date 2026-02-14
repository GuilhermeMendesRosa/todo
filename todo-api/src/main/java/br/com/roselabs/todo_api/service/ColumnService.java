package br.com.roselabs.todo_api.service;

import br.com.roselabs.todo_api.dto.ColumnRequest;
import br.com.roselabs.todo_api.dto.ColumnResponse;
import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.entity.Board;
import br.com.roselabs.todo_api.entity.KanbanColumn;
import br.com.roselabs.todo_api.exception.ResourceNotFoundException;
import br.com.roselabs.todo_api.repository.ColumnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ColumnService {

    private final ColumnRepository columnRepository;
    private final BoardService boardService;

    @Transactional(readOnly = true)
    public List<ColumnResponse> findByBoardId(String boardId) {
        return columnRepository.findByBoardIdOrderByPositionAsc(boardId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ColumnResponse create(ColumnRequest request) {
        Board board = boardService.findEntityById(request.getBoardId());

        KanbanColumn column = KanbanColumn.builder()
                .id(UUID.randomUUID().toString())
                .name(request.getName())
                .position(request.getPosition())
                .board(board)
                .build();

        KanbanColumn savedColumn = columnRepository.save(column);
        return toResponse(savedColumn);
    }

    @Transactional
    public ColumnResponse update(String id, ColumnRequest request) {
        KanbanColumn column = columnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Column", id));

        Board board = boardService.findEntityById(request.getBoardId());

        column.setName(request.getName());
        column.setPosition(request.getPosition());
        column.setBoard(board);

        KanbanColumn updatedColumn = columnRepository.save(column);
        return toResponse(updatedColumn);
    }

    @Transactional
    public DeleteResponse delete(String id) {
        KanbanColumn column = columnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Column", id));

        columnRepository.delete(column);
        return DeleteResponse.ok();
    }

    public KanbanColumn findEntityById(String id) {
        return columnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Column", id));
    }

    private ColumnResponse toResponse(KanbanColumn column) {
        return ColumnResponse.builder()
                .id(column.getId())
                .name(column.getName())
                .position(column.getPosition())
                .boardId(column.getBoard().getId())
                .build();
    }
}

