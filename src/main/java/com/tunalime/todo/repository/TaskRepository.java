package com.tunalime.todo.repository;

import com.tunalime.todo.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByCompleted(boolean completed);

    @Query("""
            SELECT t FROM Task t
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    List<Task> search(@Param("keyword") String keyword);
}
