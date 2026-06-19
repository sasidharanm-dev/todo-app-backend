package com.sasidharan.todoapp.service;

import com.sasidharan.todoapp.exception.TaskNotFoundException;
import com.sasidharan.todoapp.model.Task;
import com.sasidharan.todoapp.model.TaskStatus;
import com.sasidharan.todoapp.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TaskService. These use Mockito to fake the repository
 * layer, so they test business logic only - no real MySQL or Redis
 * needed to run them (good for fast feedback while coding, and for CI).
 *
 * Note: these tests verify the SERVICE logic, not the caching itself.
 * Caching is a Spring AOP proxy concern - to actually verify cache
 * hits/misses you'd write a separate @SpringBootTest with a real or
 * embedded Redis, which is a good "next step" exercise if you want to
 * go deeper (mentioned in the README).
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task sampleTask;

    @BeforeEach
    void setUp() {
        sampleTask = new Task();
        sampleTask.setId(1L);
        sampleTask.setTitle("Write resume");
        sampleTask.setDescription("Finish the developer version");
        sampleTask.setStatus(TaskStatus.PENDING);
    }

    @Test
    void getAllTasks_returnsAllTasksFromRepository() {
        when(taskRepository.findAll()).thenReturn(List.of(sampleTask));

        List<Task> result = taskService.getAllTasks();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Write resume");
        verify(taskRepository, times(1)).findAll();
    }

    @Test
    void getTaskById_whenExists_returnsTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

        Task result = taskService.getTaskById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getTaskById_whenMissing_throwsException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createTask_savesAndReturnsTask() {
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        Task result = taskService.createTask(sampleTask);

        assertThat(result.getTitle()).isEqualTo("Write resume");
        verify(taskRepository, times(1)).save(sampleTask);
    }

    @Test
    void updateTask_whenExists_updatesFields() {
        Task updates = new Task();
        updates.setTitle("Write resume v2");
        updates.setDescription("Add Redis section");
        updates.setStatus(TaskStatus.IN_PROGRESS);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        Task result = taskService.updateTask(1L, updates);

        assertThat(result.getTitle()).isEqualTo("Write resume v2");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    void deleteTask_whenMissing_throwsException() {
        when(taskRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(99L))
                .isInstanceOf(TaskNotFoundException.class);

        verify(taskRepository, never()).deleteById(any());
    }
}
