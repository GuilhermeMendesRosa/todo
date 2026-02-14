package br.com.roselabs.todo_api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeleteResponse {

    private String status;

    public static DeleteResponse ok() {
        return DeleteResponse.builder().status("ok").build();
    }
}

