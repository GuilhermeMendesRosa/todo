package br.com.roselabs.todo_api.service;

import br.com.roselabs.todo_api.dto.BoardRequest;
import br.com.roselabs.todo_api.dto.BoardResponse;
import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.entity.Board;
import br.com.roselabs.todo_api.exception.ResourceNotFoundException;
import br.com.roselabs.todo_api.repository.BoardRepository;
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
class BoardServiceTest {

    @Mock
    private BoardRepository boardRepository;

    @InjectMocks
    private BoardService boardService;

    private Board board;
    private BoardRequest boardRequest;

    @BeforeEach
    void setUp() {
        board = Board.builder()
                .id("board-1")
                .name("Projeto A")
                .build();

        boardRequest = BoardRequest.builder()
                .name("Projeto A")
                .build();
    }

    @Test
    @DisplayName("Should return all boards")
    void findAll_ShouldReturnAllBoards() {
        Board board2 = Board.builder()
                .id("board-2")
                .name("Projeto B")
                .build();

        when(boardRepository.findAll()).thenReturn(Arrays.asList(board, board2));

        List<BoardResponse> result = boardService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Projeto A");
        assertThat(result.get(1).getName()).isEqualTo("Projeto B");
        verify(boardRepository).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no boards exist")
    void findAll_ShouldReturnEmptyList_WhenNoBoardsExist() {
        when(boardRepository.findAll()).thenReturn(List.of());

        List<BoardResponse> result = boardService.findAll();

        assertThat(result).isEmpty();
        verify(boardRepository).findAll();
    }

    @Test
    @DisplayName("Should create a new board")
    void create_ShouldCreateNewBoard() {
        when(boardRepository.save(any(Board.class))).thenReturn(board);

        BoardResponse result = boardService.create(boardRequest);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Projeto A");
        verify(boardRepository).save(any(Board.class));
    }

    @Test
    @DisplayName("Should update an existing board")
    void update_ShouldUpdateExistingBoard() {
        BoardRequest updateRequest = BoardRequest.builder()
                .name("Projeto A Atualizado")
                .build();

        Board updatedBoard = Board.builder()
                .id("board-1")
                .name("Projeto A Atualizado")
                .build();

        when(boardRepository.findById("board-1")).thenReturn(Optional.of(board));
        when(boardRepository.save(any(Board.class))).thenReturn(updatedBoard);

        BoardResponse result = boardService.update("board-1", updateRequest);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Projeto A Atualizado");
        verify(boardRepository).findById("board-1");
        verify(boardRepository).save(any(Board.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent board")
    void update_ShouldThrowException_WhenBoardNotFound() {
        when(boardRepository.findById("non-existent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> boardService.update("non-existent", boardRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Board not found");
    }

    @Test
    @DisplayName("Should delete an existing board")
    void delete_ShouldDeleteExistingBoard() {
        when(boardRepository.findById("board-1")).thenReturn(Optional.of(board));

        DeleteResponse result = boardService.delete("board-1");

        assertThat(result.getStatus()).isEqualTo("ok");
        verify(boardRepository).findById("board-1");
        verify(boardRepository).delete(board);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent board")
    void delete_ShouldThrowException_WhenBoardNotFound() {
        when(boardRepository.findById("non-existent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> boardService.delete("non-existent"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Board not found");
    }

    @Test
    @DisplayName("Should find board entity by id")
    void findEntityById_ShouldReturnBoard() {
        when(boardRepository.findById("board-1")).thenReturn(Optional.of(board));

        Board result = boardService.findEntityById("board-1");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("board-1");
        verify(boardRepository).findById("board-1");
    }

    @Test
    @DisplayName("Should throw exception when finding non-existent board entity")
    void findEntityById_ShouldThrowException_WhenBoardNotFound() {
        when(boardRepository.findById("non-existent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> boardService.findEntityById("non-existent"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Board not found");
    }
}

