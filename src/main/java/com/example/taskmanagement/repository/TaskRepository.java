package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TaskRepository {

    private final ConcurrentHashMap<Long , Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public Task save(Task task)
    {
        if(task.getId() == null)
        {
            task.setId(idGenerator.incrementAndGet());
        }
        tasks.put(task.getId(),task);

        return task;
    }

    public List<Task> findAll()
    {

        return new ArrayList<>(tasks.values());
    }

    public Optional<Task> findById(Long id)
    {
        return Optional.ofNullable(tasks.get(id));

    }

    public List<Task> findByUserId(Long userId)
    {
        List<Task> result = new ArrayList<>();

        for(Task task : tasks.values())
        {
            if(task.getUserId().equals(userId))
            {
                result.add(task);
            }
        }
        return result;
    }

    public List<Task> findByStatus(TaskStatus status)
    {
        List<Task> result = new ArrayList<>();
        for(Task task: tasks.values())
        {
            if(task.getStatus()==status)
            {
                result.add(task);
            }
        }
        return  result;
    }

    public  boolean existsById(Long id)
    {

        return tasks.containsKey(id);
    }

    public boolean deleteById(Long id)
    {
        return tasks.remove(id) != null;
    }
    public boolean existsByUserId(Long userId) {
        return tasks.values().stream()
                .anyMatch(task -> userId.equals(task.getUserId()));
    }
}
