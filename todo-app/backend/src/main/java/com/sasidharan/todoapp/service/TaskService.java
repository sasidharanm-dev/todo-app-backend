package com.sasidharan.todoapp.service;

import com.sasidharan.todoapp.exception.TaskNotFoundException;
import com.sasidharan.todoapp.model.Task;
import com.sasidharan.todoapp.model.TaskStatus;
import com.sasidharan.todoapp.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for tasks, including the Redis caching strategy.
 *
 * CACHING STRATEGY (read carefully - this is the part to explain in interviews):
 *
 * 1. getAllTasks() and getTaskById() are annotated @Cacheable. The first
 *    call hits MySQL and stores the result in Redis under a cache key.
 *    Every call after that (within the TTL) is served straight from
 *    Redis, skipping the database entirely. This matters because in a
 *    real app, the task list is read far more often than it's written
 *    (every page load reads it; writes only happen when a user adds/
 *    edits a task) - exactly the read-heavy pattern caching helps with.
 *
 * 2. createTask(), updateTask(), and deleteTask() are annotated
 *    @CacheEvict. Any write immediately invalidates the relevant cache
 *    entries, so the next read is forced back to MySQL and the cache is
 *    repopulated with fresh data. This is what prevents stale reads -
 *    without eviction on write, a user could update a task and still
 *    see the old version on their next page load until the TTL expired.
 *
 * 3. We cache two different things separately: the full list ("tasks"
 *    cache, key "all") and individual tasks by ID ("task" cache, key =
 *    task ID). A write evicts BOTH, because changing one task also
 *    changes what the full list should look like.
 */
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    @Cacheable(value = "tasks", key = "'all'")
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Cacheable(value = "tasks", key = "'status:' + #status")
    public List<Task> getTasksByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status);
    }

    @Cacheable(value = "task", key = "#id")
    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));
    }

    @CacheEvict(value = "tasks", allEntries = true)
    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    @CacheEvict(value = {"tasks", "task"}, allEntries = true)
    public Task updateTask(Long id, Task updatedTask) {
        Task existing = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        existing.setTitle(updatedTask.getTitle());
        existing.setDescription(updatedTask.getDescription());
        existing.setStatus(updatedTask.getStatus());

        return taskRepository.save(existing);
    }

    @CacheEvict(value = {"tasks", "task"}, allEntries = true)
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }
}
