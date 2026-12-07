package com.example.TestHelllo.services;

import com.example.TestHelllo.models.User;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class UserService {


    private final List<User> users = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    public List<User> getAllUsers() {
        return users;
    }

    public User getUserById(int id) {
        return users.stream()
                .filter(u -> u.getId() == id)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь с ID " + id + " не найден"));
    }

    public User createUser(User user) {
        if (user.getName() == null || user.getName().isBlank() ||
                user.getGroup() == null || user.getGroup().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Имя и группа обязательны");
        }
        user.setId(idCounter.getAndIncrement());
        users.add(user);
        return user;
    }

    public User updateUser(int id, User updatedUser) {
        User existingUser = getUserById(id);

        if (updatedUser.getName() != null) existingUser.setName(updatedUser.getName());
        if (updatedUser.getGroup() != null) existingUser.setGroup(updatedUser.getGroup());

        return existingUser;
    }

    public void deleteUser(int id) {
        User userToRemove = getUserById(id);
        users.remove(userToRemove);
    }
}