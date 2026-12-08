package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.User;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class UserRepository {

    private final ConcurrentHashMap<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public User save(User user)
    {
        if(user.getId() == null)
        {
            user.setId(idGenerator.incrementAndGet());
        }

        users.put(user.getId(),user);

        return user;
    }

    public List<User> findAll()
    {
        return new ArrayList<>(users.values());
    }

    public Optional<User> findById(Long id)
    {
        return Optional.ofNullable(users.get(id));
    }

    public boolean existsById(Long id)
    {
        return users.containsKey(id);
    }

    public boolean deleteById(Long id)
    {
        return users.remove(id) != null;
    }

}
