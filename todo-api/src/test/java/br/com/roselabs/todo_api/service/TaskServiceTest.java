package br.com.roselabs.todo_api.service;

import br.com.roselabs.todo_api.dto.DeleteResponse;
import br.com.roselabs.todo_api.dto.TaskRequest;
import br.com.roselabs.todo_api.dto.TaskResponse;
import br.com.roselabs.todo_api.entity.Board;
import br.com.roselabs.todo_api.entity.KanbanColumn;
import br.com.roselabs.todo_api.entity.Task;
import br.com.roselabs.todo_api.exception.ResourceNotFoundException;
import br.com.roselabs.todo_api.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ColumnService columnService;

    @InjectMocks
    private TaskService taskService;

    private Board board;
    private KanbanColumn column;
    private Task task;
    private TaskRequest taskRequest;
    private Instant now;

    @BeforeEach
    void setUp() {
        now = Instant.parse("2026-02-05T10:00:00Z");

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

        task = Task.builder()
                .id("task-1")
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(Instant.parse("2026-02-10T23:59:59Z"))
                .completed(false)
                .tags(Arrays.asList("backend", "segurança"))
                .column(column)
                .build();

        taskRequest = TaskRequest.builder()
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(Instant.parse("2026-02-10T23:59:59Z"))
                .completed(false)
                .tags(Arrays.asList("backend", "segurança"))
                .columnId("column-1")
                .build();
    }

    @Test
    @DisplayName("Should return all tasks for a column")
    void findByColumnId_ShouldReturnAllTasks() {
        Task task2 = Task.builder()
                .id("task-2")
                .name("Criar testes")
                .position(1)
                .createdAt(now)
                .completed(false)
                .tags(List.of("testing"))
                .column(column)
                .build();

        when(taskRepository.findByColumnIdOrderByPositionAsc("column-1"))
                .thenReturn(Arrays.asList(task, task2));

        List<TaskResponse> result = taskService.findByColumnId("column-1");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Implementar autenticação");
        assertThat(result.get(1).getName()).isEqualTo("Criar testes");
        verify(taskRepository).findByColumnIdOrderByPositionAsc("column-1");
    }

    @Test
    @DisplayName("Should return empty list when no tasks exist")
    void findByColumnId_ShouldReturnEmptyList_WhenNoTasksExist() {
        when(taskRepository.findByColumnIdOrderByPositionAsc("column-1")).thenReturn(List.of());

        List<TaskResponse> result = taskService.findByColumnId("column-1");

        assertThat(result).isEmpty();
        verify(taskRepository).findByColumnIdOrderByPositionAsc("column-1");
    }

    @Test
    @DisplayName("Should create a new task")
    void create_ShouldCreateNewTask() {
        when(columnService.findEntityById("column-1")).thenReturn(column);
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponse result = taskService.create("column-1", taskRequest);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Implementar autenticação");
        assertThat(result.getPosition()).isEqualTo(0);
        assertThat(result.getCompleted()).isFalse();
        assertThat(result.getTags()).containsExactly("backend", "segurança");
        assertThat(result.getColumnId()).isEqualTo("column-1");
        verify(columnService).findEntityById("column-1");
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("Should create a task with default values when optional fields are null")
    void create_ShouldUseDefaultValues_WhenOptionalFieldsAreNull() {
        TaskRequest minimalRequest = TaskRequest.builder()
                .name("Nova tarefa")
                .position(0)
                .completed(false)
                .columnId("column-1")
                .build();

        Task savedTask = Task.builder()
                .id("task-2")
                .name("Nova tarefa")
                .position(0)
                .createdAt(Instant.now())
                .completed(false)
                .tags(List.of())
                .column(column)
                .build();

        when(columnService.findEntityById("column-1")).thenReturn(column);
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        TaskResponse result = taskService.create("column-1", minimalRequest);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Nova tarefa");
        assertThat(result.getTags()).isEmpty();
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("Should throw exception when creating task with non-existent column")
    void create_ShouldThrowException_WhenColumnNotFound() {
        when(columnService.findEntityById("non-existent"))
                .thenThrow(new ResourceNotFoundException("Column", "non-existent"));

        assertThatThrownBy(() -> taskService.create("non-existent", taskRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Column not found");
    }

    @Test
    @DisplayName("Should update an existing task")
    void update_ShouldUpdateExistingTask() {
        TaskRequest updateRequest = TaskRequest.builder()
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(Instant.parse("2026-02-10T23:59:59Z"))
                .completed(true)
                .tags(Arrays.asList("backend", "segurança"))
                .columnId("column-1")
                .build();

        Task updatedTask = Task.builder()
                .id("task-1")
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(Instant.parse("2026-02-10T23:59:59Z"))
                .completed(true)
                .tags(Arrays.asList("backend", "segurança"))
                .column(column)
                .build();

        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));
        when(columnService.findEntityById("column-1")).thenReturn(column);
        when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);

        TaskResponse result = taskService.update("task-1", updateRequest);

        assertThat(result).isNotNull();
        assertThat(result.getCompleted()).isTrue();
        verify(taskRepository).findById("task-1");
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent task")
    void update_ShouldThrowException_WhenTaskNotFound() {
        when(taskRepository.findById("non-existent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.update("non-existent", taskRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Task not found");
    }

    @Test
    @DisplayName("Should delete an existing task")
    void delete_ShouldDeleteExistingTask() {
        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));

        DeleteResponse result = taskService.delete("task-1");

        assertThat(result.getStatus()).isEqualTo("ok");
        verify(taskRepository).findById("task-1");
        verify(taskRepository).delete(task);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent task")
    void delete_ShouldThrowException_WhenTaskNotFound() {
        when(taskRepository.findById("non-existent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.delete("non-existent"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Task not found");
    }

    @Test
    @DisplayName("Should move task to another column")
    void update_ShouldMoveTaskToAnotherColumn() {
        KanbanColumn newColumn = KanbanColumn.builder()
                .id("column-2")
                .name("Fazendo")
                .position(1)
                .board(board)
                .build();

        TaskRequest moveRequest = TaskRequest.builder()
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(Instant.parse("2026-02-10T23:59:59Z"))
                .completed(false)
                .tags(Arrays.asList("backend", "segurança"))
                .columnId("column-2")
                .build();

        Task movedTask = Task.builder()
                .id("task-1")
                .name("Implementar autenticação")
                .position(0)
                .createdAt(now)
                .dueDate(Instant.parse("2026-02-10T23:59:59Z"))
                .completed(false)
                .tags(Arrays.asList("backend", "segurança"))
                .column(newColumn)
                .build();

        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));
        when(columnService.findEntityById("column-2")).thenReturn(newColumn);
        when(taskRepository.save(any(Task.class))).thenReturn(movedTask);

        TaskResponse result = taskService.update("task-1", moveRequest);

        assertThat(result).isNotNull();
        assertThat(result.getColumnId()).isEqualTo("column-2");
        verify(columnService).findEntityById("column-2");
        verify(taskRepository).save(any(Task.class));
    }
}

