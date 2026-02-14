package br.com.roselabs.todo_api.service;

import br.com.roselabs.todo_api.dto.ColumnRequest;
import br.com.roselabs.todo_api.dto.ColumnResponse;
import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.entity.Board;
import br.com.roselabs.todo_api.entity.KanbanColumn;
import br.com.roselabs.todo_api.exception.ResourceNotFoundException;
import br.com.roselabs.todo_api.repository.ColumnRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ColumnServiceTest {

    @Mock
    private ColumnRepository columnRepository;

    @Mock
    private BoardService boardService;

    @InjectMocks
    private ColumnService columnService;

    private Board board;
    private KanbanColumn column;
    private ColumnRequest columnRequest;

    @BeforeEach
    void setUp() {
        board = Board.builder()
                .id("board-1")
                .name("Projeto A")
                .build();

        column = KanbanColumn.builder()
                .id("column-1")
                .name("A Fazer")
                .position(0)
                .board(board)
                .build();

        columnRequest = ColumnRequest.builder()
                .name("A Fazer")
                .position(0)
                .boardId("board-1")
                .build();
    }

    @Test
    @DisplayName("Should return all columns for a board")
    void findByBoardId_ShouldReturnAllColumns() {
        KanbanColumn column2 = KanbanColumn.builder()
                .id("column-2")
                .name("Fazendo")
                .position(1)
                .board(board)
                .build();

        when(columnRepository.findByBoardIdOrderByPositionAsc("board-1"))
                .thenReturn(Arrays.asList(column, column2));

        List<ColumnResponse> result = columnService.findByBoardId("board-1");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("A Fazer");
        assertThat(result.get(1).getName()).isEqualTo("Fazendo");
        verify(columnRepository).findByBoardIdOrderByPositionAsc("board-1");
    }

    @Test
    @DisplayName("Should return empty list when no columns exist")
    void findByBoardId_ShouldReturnEmptyList_WhenNoColumnsExist() {
        when(columnRepository.findByBoardIdOrderByPositionAsc("board-1")).thenReturn(List.of());

        List<ColumnResponse> result = columnService.findByBoardId("board-1");

        assertThat(result).isEmpty();
        verify(columnRepository).findByBoardIdOrderByPositionAsc("board-1");
    }

    @Test
    @DisplayName("Should create a new column")
    void create_ShouldCreateNewColumn() {
        when(boardService.findEntityById("board-1")).thenReturn(board);
        when(columnRepository.save(any(KanbanColumn.class))).thenReturn(column);

        ColumnResponse result = columnService.create(columnRequest);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("A Fazer");
        assertThat(result.getPosition()).isEqualTo(0);
        assertThat(result.getBoardId()).isEqualTo("board-1");
        verify(boardService).findEntityById("board-1");
        verify(columnRepository).save(any(KanbanColumn.class));
    }

    @Test
    @DisplayName("Should throw exception when creating column with non-existent board")
    void create_ShouldThrowException_WhenBoardNotFound() {
        when(boardService.findEntityById("non-existent"))
                .thenThrow(new ResourceNotFoundException("Board", "non-existent"));

        ColumnRequest request = ColumnRequest.builder()
                .name("A Fazer")
                .position(0)
                .boardId("non-existent")
                .build();

        assertThatThrownBy(() -> columnService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Board not found");
    }

    @Test
    @DisplayName("Should update an existing column")
    void update_ShouldUpdateExistingColumn() {
        ColumnRequest updateRequest = ColumnRequest.builder()
                .name("A Fazer Urgente")
                .position(0)
                .boardId("board-1")
                .build();

        KanbanColumn updatedColumn = KanbanColumn.builder()
                .id("column-1")
                .name("A Fazer Urgente")
                .position(0)
                .board(board)
                .build();

        when(columnRepository.findById("column-1")).thenReturn(Optional.of(column));
        when(boardService.findEntityById("board-1")).thenReturn(board);
        when(columnRepository.save(any(KanbanColumn.class))).thenReturn(updatedColumn);

        ColumnResponse result = columnService.update("column-1", updateRequest);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("A Fazer Urgente");
        verify(columnRepository).findById("column-1");
        verify(columnRepository).save(any(KanbanColumn.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent column")
    void update_ShouldThrowException_WhenColumnNotFound() {
        when(columnRepository.findById("non-existent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> columnService.update("non-existent", columnRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Column not found");
    }

    @Test
    @DisplayName("Should delete an existing column")
    void delete_ShouldDeleteExistingColumn() {
        when(columnRepository.findById("column-1")).thenReturn(Optional.of(column));

        DeleteResponse result = columnService.delete("column-1");

        assertThat(result.getStatus()).isEqualTo("ok");
        verify(columnRepository).findById("column-1");
        verify(columnRepository).delete(column);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent column")
    void delete_ShouldThrowException_WhenColumnNotFound() {
        when(columnRepository.findById("non-existent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> columnService.delete("non-existent"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Column not found");
    }

    @Test
    @DisplayName("Should find column entity by id")
    void findEntityById_ShouldReturnColumn() {
        when(columnRepository.findById("column-1")).thenReturn(Optional.of(column));

        KanbanColumn result = columnService.findEntityById("column-1");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("column-1");
        verify(columnRepository).findById("column-1");
    }

    @Test
    @DisplayName("Should throw exception when finding non-existent column entity")
    void findEntityById_ShouldThrowException_WhenColumnNotFound() {
        when(columnRepository.findById("non-existent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> columnService.findEntityById("non-existent"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Column not found");
    }
}

