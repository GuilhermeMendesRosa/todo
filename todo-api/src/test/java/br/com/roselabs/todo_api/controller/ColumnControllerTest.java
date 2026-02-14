package br.com.roselabs.todo_api.controller;

import br.com.roselabs.todo_api.dto.ColumnRequest;
import br.com.roselabs.todo_api.dto.ColumnResponse;
import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.exception.GlobalExceptionHandler;
import br.com.roselabs.todo_api.exception.ResourceNotFoundException;
import br.com.roselabs.todo_api.service.ColumnService;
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
class ColumnControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ColumnService columnService;

    @InjectMocks
    private ColumnController columnController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(columnController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("GET /api/v1/column/from/{boardId} - Should return all columns for a board")
    void findByBoardId_ShouldReturnAllColumns() throws Exception {
        ColumnResponse column1 = ColumnResponse.builder()
                .id("column-1")
                .name("A Fazer")
                .position(0)
                .boardId("board-1")
                .build();
        ColumnResponse column2 = ColumnResponse.builder()
                .id("column-2")
                .name("Fazendo")
                .position(1)
                .boardId("board-1")
                .build();

        when(columnService.findByBoardId("board-1")).thenReturn(Arrays.asList(column1, column2));

        mockMvc.perform(get("/api/v1/column/from/board-1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("column-1"))
                .andExpect(jsonPath("$[0].name").value("A Fazer"))
                .andExpect(jsonPath("$[0].position").value(0))
                .andExpect(jsonPath("$[0].boardId").value("board-1"))
                .andExpect(jsonPath("$[1].id").value("column-2"))
                .andExpect(jsonPath("$[1].name").value("Fazendo"));

        verify(columnService).findByBoardId("board-1");
    }

    @Test
    @DisplayName("GET /api/v1/column/from/{boardId} - Should return empty list")
    void findByBoardId_ShouldReturnEmptyList() throws Exception {
        when(columnService.findByBoardId("board-1")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/column/from/board-1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(columnService).findByBoardId("board-1");
    }

    @Test
    @DisplayName("POST /api/v1/column - Should create new column")
    void create_ShouldCreateNewColumn() throws Exception {
        ColumnRequest request = ColumnRequest.builder()
                .name("A Fazer")
                .position(0)
                .boardId("board-1")
                .build();
        ColumnResponse response = ColumnResponse.builder()
                .id("column-1")
                .name("A Fazer")
                .position(0)
                .boardId("board-1")
                .build();

        when(columnService.create(any(ColumnRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/column")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("column-1"))
                .andExpect(jsonPath("$.name").value("A Fazer"))
                .andExpect(jsonPath("$.position").value(0))
                .andExpect(jsonPath("$.boardId").value("board-1"));

        verify(columnService).create(any(ColumnRequest.class));
    }

    @Test
    @DisplayName("POST /api/v1/column - Should return 400 when name is blank")
    void create_ShouldReturnBadRequest_WhenNameIsBlank() throws Exception {
        ColumnRequest request = ColumnRequest.builder()
                .name("")
                .position(0)
                .boardId("board-1")
                .build();

        mockMvc.perform(post("/api/v1/column")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    @DisplayName("POST /api/v1/column - Should return 400 when position is null")
    void create_ShouldReturnBadRequest_WhenPositionIsNull() throws Exception {
        ColumnRequest request = ColumnRequest.builder()
                .name("A Fazer")
                .position(null)
                .boardId("board-1")
                .build();

        mockMvc.perform(post("/api/v1/column")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /api/v1/column - Should return 400 when boardId is blank")
    void create_ShouldReturnBadRequest_WhenBoardIdIsBlank() throws Exception {
        ColumnRequest request = ColumnRequest.builder()
                .name("A Fazer")
                .position(0)
                .boardId("")
                .build();

        mockMvc.perform(post("/api/v1/column")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("PUT /api/v1/column/{columnId} - Should update column")
    void update_ShouldUpdateColumn() throws Exception {
        ColumnRequest request = ColumnRequest.builder()
                .name("A Fazer Urgente")
                .position(0)
                .boardId("board-1")
                .build();
        ColumnResponse response = ColumnResponse.builder()
                .id("column-1")
                .name("A Fazer Urgente")
                .position(0)
                .boardId("board-1")
                .build();

        when(columnService.update(eq("column-1"), any(ColumnRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/column/column-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("column-1"))
                .andExpect(jsonPath("$.name").value("A Fazer Urgente"));

        verify(columnService).update(eq("column-1"), any(ColumnRequest.class));
    }

    @Test
    @DisplayName("PUT /api/v1/column/{columnId} - Should return 404 when column not found")
    void update_ShouldReturnNotFound_WhenColumnNotFound() throws Exception {
        ColumnRequest request = ColumnRequest.builder()
                .name("A Fazer")
                .position(0)
                .boardId("board-1")
                .build();

        when(columnService.update(eq("non-existent"), any(ColumnRequest.class)))
                .thenThrow(new ResourceNotFoundException("Column", "non-existent"));

        mockMvc.perform(put("/api/v1/column/non-existent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("DELETE /api/v1/column/{columnId} - Should delete column")
    void delete_ShouldDeleteColumn() throws Exception {
        when(columnService.delete("column-1")).thenReturn(DeleteResponse.ok());

        mockMvc.perform(delete("/api/v1/column/column-1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("ok"));

        verify(columnService).delete("column-1");
    }

    @Test
    @DisplayName("DELETE /api/v1/column/{columnId} - Should return 404 when column not found")
    void delete_ShouldReturnNotFound_WhenColumnNotFound() throws Exception {
        when(columnService.delete("non-existent"))
                .thenThrow(new ResourceNotFoundException("Column", "non-existent"));

        mockMvc.perform(delete("/api/v1/column/non-existent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
}

