package br.com.roselabs.todo_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColumnRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Position is required")
    private Integer position;

    @NotBlank(message = "Board ID is required")
    private String boardId;
}

