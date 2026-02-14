package br.com.roselabs.todo_api.repository;

import br.com.roselabs.todo_api.entity.KanbanColumn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ColumnRepository extends JpaRepository<KanbanColumn, String> {

    List<KanbanColumn> findByBoardIdOrderByPositionAsc(String boardId);
}

