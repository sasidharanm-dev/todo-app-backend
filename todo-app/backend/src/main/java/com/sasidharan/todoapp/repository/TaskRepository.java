package com.sasidharan.todoapp.repository;

import com.sasidharan.todoapp.model.Task;
import com.sasidharan.todoapp.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA generates the implementation of this interface at
 * runtime - we just declare what queries we need.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStatus(TaskStatus status);
}
