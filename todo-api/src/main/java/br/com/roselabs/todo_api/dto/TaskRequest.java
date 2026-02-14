package br.com.roselabs.todo_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Position is required")
    private Integer position;

    private Instant createdAt;

    private Instant dueDate;

    @NotNull(message = "Completed status is required")
    private Boolean completed;

    private List<String> tags;

    @NotBlank(message = "Column ID is required")
    private String columnId;
}

