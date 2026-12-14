package com.example.TestHelllo.services;
import com.example.TestHelllo.models.User;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class UserService {
    private final List<User> users = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    @PostConstruct
    public void init() {
        User u1 = new User();
        u1.setId(idCounter.getAndIncrement());
        u1.setName("Жишко Глеб");
        u1.setGroup("477");
        users.add(u1);

        User u2 = new User();
        u2.setId(idCounter.getAndIncrement());
        u2.setName("Иванов Иван");
        u2.setGroup("478");
        users.add(u2);

        User u3 = new User();
        u3.setId(idCounter.getAndIncrement());
        u3.setName("Петров Петр");
        u3.setGroup("479");
        users.add(u3);

        User u4 = new User();
        u4.setId(idCounter.getAndIncrement());
        u4.setName("Сидоров Сидор");
        u4.setGroup("480");
        users.add(u4);

        System.out.println("LR15: Инициализировано пользователей: " + users.size());
    }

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