package com.demo.user.service;

import com.demo.user.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UserService {

    private final List<User> users = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public UserService() {
        users.add(new User(idCounter.getAndIncrement(), "John Doe", "john@example.com", "ADMIN"));
        users.add(new User(idCounter.getAndIncrement(), "Jane Smith", "jane@example.com", "USER"));
        users.add(new User(idCounter.getAndIncrement(), "Bob Johnson", "bob@example.com", "USER"));
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    public Optional<User> getUserById(Long id) {
        return users.stream()
                .filter(user -> user.getId().equals(id))
                .findFirst();
    }

    public User createUser(User user) {
        user.setId(idCounter.getAndIncrement());
        users.add(user);
        return user;
    }
}
