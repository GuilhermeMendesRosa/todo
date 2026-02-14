package br.com.roselabs.todo_api.controller;

import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.dto.TaskRequest;
import br.com.roselabs.todo_api.dto.TaskResponse;
import br.com.roselabs.todo_api.exception.GlobalExceptionHandler;
import br.com.roselabs.todo_api.exception.ResourceNotFoundException;
import br.com.roselabs.todo_api.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    private ObjectMapper objectMapper;
    private Instant now;
    private Instant dueDate;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(taskController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        now = Instant.parse("2026-02-05T10:00:00Z");
        dueDate = Instant.parse("2026-02-10T23:59:59Z");
    }

    @Test
    @DisplayName("GET /api/v1/task/from/{columnId} - Should return all tasks for a column")
    void findByColumnId_ShouldReturnAllTasks() throws Exception {
        TaskResponse task1 = TaskResponse.builder()
                .id("task-1")
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(dueDate)
                .completed(false)
                .tags(Arrays.asList("backend", "segurança"))
                .columnId("column-1")
                .build();
        TaskResponse task2 = TaskResponse.builder()
                .id("task-2")
                .name("Criar testes")
                .position(1)
                .createdAt(now)
                .completed(false)
                .tags(List.of("testing"))
                .columnId("column-1")
                .build();

        when(taskService.findByColumnId("column-1")).thenReturn(Arrays.asList(task1, task2));

        mockMvc.perform(get("/api/v1/task/from/column-1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("task-1"))
                .andExpect(jsonPath("$[0].name").value("Implementar autenticação"))
                .andExpect(jsonPath("$[0].position").value(0))
                .andExpect(jsonPath("$[0].completed").value(false))
                .andExpect(jsonPath("$[0].tags").isArray())
                .andExpect(jsonPath("$[0].tags.length()").value(2))
                .andExpect(jsonPath("$[0].columnId").value("column-1"));

        verify(taskService).findByColumnId("column-1");
    }

    @Test
    @DisplayName("GET /api/v1/task/from/{columnId} - Should return empty list")
    void findByColumnId_ShouldReturnEmptyList() throws Exception {
        when(taskService.findByColumnId("column-1")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/task/from/column-1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(taskService).findByColumnId("column-1");
    }

    @Test
    @DisplayName("POST /api/v1/task/from/{columnId} - Should create new task")
    void create_ShouldCreateNewTask() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(dueDate)
                .completed(false)
                .tags(Arrays.asList("backend", "segurança"))
                .columnId("column-1")
                .build();
        TaskResponse response = TaskResponse.builder()
                .id("task-1")
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(dueDate)
                .completed(false)
                .tags(Arrays.asList("backend", "segurança"))
                .columnId("column-1")
                .build();

        when(taskService.create(eq("column-1"), any(TaskRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/task/from/column-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("task-1"))
                .andExpect(jsonPath("$.name").value("Implementar autenticação"))
                .andExpect(jsonPath("$.position").value(0))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.columnId").value("column-1"));

        verify(taskService).create(eq("column-1"), any(TaskRequest.class));
    }

    @Test
    @DisplayName("POST /api/v1/task/from/{columnId} - Should return 400 when name is blank")
    void create_ShouldReturnBadRequest_WhenNameIsBlank() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .name("")
                .position(0)
                .completed(false)
                .columnId("column-1")
                .build();

        mockMvc.perform(post("/api/v1/task/from/column-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    @DisplayName("POST /api/v1/task/from/{columnId} - Should return 400 when position is null")
    void create_ShouldReturnBadRequest_WhenPositionIsNull() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .name("Task")
                .position(null)
                .completed(false)
                .columnId("column-1")
                .build();

        mockMvc.perform(post("/api/v1/task/from/column-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /api/v1/task/from/{columnId} - Should return 400 when completed is null")
    void create_ShouldReturnBadRequest_WhenCompletedIsNull() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .name("Task")
                .position(0)
                .completed(null)
                .columnId("column-1")
                .build();

        mockMvc.perform(post("/api/v1/task/from/column-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("PUT /api/v1/task/{taskId} - Should update task")
    void update_ShouldUpdateTask() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(dueDate)
                .completed(true)
                .tags(Arrays.asList("backend", "segurança"))
                .columnId("column-1")
                .build();
        TaskResponse response = TaskResponse.builder()
                .id("task-1")
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(dueDate)
                .completed(true)
                .tags(Arrays.asList("backend", "segurança"))
                .columnId("column-1")
                .build();

        when(taskService.update(eq("task-1"), any(TaskRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/task/task-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("task-1"))
                .andExpect(jsonPath("$.completed").value(true));

        verify(taskService).update(eq("task-1"), any(TaskRequest.class));
    }

    @Test
    @DisplayName("PUT /api/v1/task/{taskId} - Should return 404 when task not found")
    void update_ShouldReturnNotFound_WhenTaskNotFound() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .name("Task")
                .position(0)
                .completed(false)
                .columnId("column-1")
                .build();

        when(taskService.update(eq("non-existent"), any(TaskRequest.class)))
                .thenThrow(new ResourceNotFoundException("Task", "non-existent"));

        mockMvc.perform(put("/api/v1/task/non-existent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("DELETE /api/v1/task/{taskId} - Should delete task")
    void delete_ShouldDeleteTask() throws Exception {
        when(taskService.delete("task-1")).thenReturn(DeleteResponse.ok());

        mockMvc.perform(delete("/api/v1/task/task-1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("ok"));

        verify(taskService).delete("task-1");
    }

    @Test
    @DisplayName("DELETE /api/v1/task/{taskId} - Should return 404 when task not found")
    void delete_ShouldReturnNotFound_WhenTaskNotFound() throws Exception {
        when(taskService.delete("non-existent"))
                .thenThrow(new ResourceNotFoundException("Task", "non-existent"));

        mockMvc.perform(delete("/api/v1/task/non-existent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("POST /api/v1/task/from/{columnId} - Should return 404 when column not found")
    void create_ShouldReturnNotFound_WhenColumnNotFound() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .name("Task")
                .position(0)
                .completed(false)
                .columnId("non-existent")
                .build();

        when(taskService.create(eq("non-existent"), any(TaskRequest.class)))
                .thenThrow(new ResourceNotFoundException("Column", "non-existent"));

        mockMvc.perform(post("/api/v1/task/from/non-existent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}

