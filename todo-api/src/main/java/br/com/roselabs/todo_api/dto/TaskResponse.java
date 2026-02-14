package br.com.roselabs.todo_api.dto;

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
public class TaskResponse {

    private String id;
    private String name;
    private Integer position;
    private Instant createdAt;
    private Instant dueDate;
    private Boolean completed;
    private List<String> tags;
    private String columnId;
}

