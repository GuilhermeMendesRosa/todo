package br.com.roselabs.todo_api.repository;

import br.com.roselabs.todo_api.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, String> {

    List<Task> findByColumnIdOrderByPositionAsc(String columnId);
}

