package br.com.roselabs.todo_api.controller;

import br.com.roselabs.todo_api.dto.BoardRequest;
import br.com.roselabs.todo_api.dto.BoardResponse;
import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.exception.GlobalExceptionHandler;
import br.com.roselabs.todo_api.exception.ResourceNotFoundException;
import br.com.roselabs.todo_api.service.BoardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BoardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BoardService boardService;

    @InjectMocks
    private BoardController boardController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(boardController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("GET /api/v1/board - Should return all boards")
    void findAll_ShouldReturnAllBoards() throws Exception {
        BoardResponse board1 = BoardResponse.builder()
                .id("board-1")
                .name("Projeto A")
                .build();
        BoardResponse board2 = BoardResponse.builder()
                .id("board-2")
                .name("Projeto B")
                .build();

        when(boardService.findAll()).thenReturn(Arrays.asList(board1, board2));

        mockMvc.perform(get("/api/v1/board"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("board-1"))
                .andExpect(jsonPath("$[0].name").value("Projeto A"))
                .andExpect(jsonPath("$[1].id").value("board-2"))
                .andExpect(jsonPath("$[1].name").value("Projeto B"));

        verify(boardService).findAll();
    }

    @Test
    @DisplayName("GET /api/v1/board - Should return empty list")
    void findAll_ShouldReturnEmptyList() throws Exception {
        when(boardService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/board"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(boardService).findAll();
    }

    @Test
    @DisplayName("POST /api/v1/board - Should create new board")
    void create_ShouldCreateNewBoard() throws Exception {
        BoardRequest request = BoardRequest.builder()
                .name("Projeto A")
                .build();
        BoardResponse response = BoardResponse.builder()
                .id("board-1")
                .name("Projeto A")
                .build();

        when(boardService.create(any(BoardRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/board")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("board-1"))
                .andExpect(jsonPath("$.name").value("Projeto A"));

        verify(boardService).create(any(BoardRequest.class));
    }

    @Test
    @DisplayName("POST /api/v1/board - Should return 400 when name is blank")
    void create_ShouldReturnBadRequest_WhenNameIsBlank() throws Exception {
        BoardRequest request = BoardRequest.builder()
                .name("")
                .build();

        mockMvc.perform(post("/api/v1/board")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    @DisplayName("PUT /api/v1/board/{boardId} - Should update board")
    void update_ShouldUpdateBoard() throws Exception {
        BoardRequest request = BoardRequest.builder()
                .name("Projeto A Atualizado")
                .build();
        BoardResponse response = BoardResponse.builder()
                .id("board-1")
                .name("Projeto A Atualizado")
                .build();

        when(boardService.update(eq("board-1"), any(BoardRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/board/board-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("board-1"))
                .andExpect(jsonPath("$.name").value("Projeto A Atualizado"));

        verify(boardService).update(eq("board-1"), any(BoardRequest.class));
    }

    @Test
    @DisplayName("PUT /api/v1/board/{boardId} - Should return 404 when board not found")
    void update_ShouldReturnNotFound_WhenBoardNotFound() throws Exception {
        BoardRequest request = BoardRequest.builder()
                .name("Projeto A")
                .build();

        when(boardService.update(eq("non-existent"), any(BoardRequest.class)))
                .thenThrow(new ResourceNotFoundException("Board", "non-existent"));

        mockMvc.perform(put("/api/v1/board/non-existent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("DELETE /api/v1/board/{boardId} - Should delete board")
    void delete_ShouldDeleteBoard() throws Exception {
        when(boardService.delete("board-1")).thenReturn(DeleteResponse.ok());

        mockMvc.perform(delete("/api/v1/board/board-1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("ok"));

        verify(boardService).delete("board-1");
    }

    @Test
    @DisplayName("DELETE /api/v1/board/{boardId} - Should return 404 when board not found")
    void delete_ShouldReturnNotFound_WhenBoardNotFound() throws Exception {
        when(boardService.delete("non-existent"))
                .thenThrow(new ResourceNotFoundException("Board", "non-existent"));

        mockMvc.perform(delete("/api/v1/board/non-existent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
}

