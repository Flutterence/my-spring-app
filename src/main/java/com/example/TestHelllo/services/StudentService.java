package com.example.TestHelllo.services;

import com.example.TestHelllo.models.Student;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class StudentService {

    private final List<Student> students = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);


    private static final String[] FIRST_NAMES = {
            "Александр", "Дмитрий", "Максим", "Сергей", "Андрей",
            "Алексей", "Артём", "Илья", "Кирилл", "Михаил",
            "Анна", "Мария", "Елена", "Дарья", "Анастасия",
            "Екатерина", "Виктория", "Полина", "София", "Алиса"
    };

    private static final String[] LAST_NAMES = {
            "Иванов", "Смирнов", "Кузнецов", "Попов", "Васильев",
            "Петров", "Соколов", "Михайлов", "Новиков", "Фёдоров",
            "Морозов", "Волков", "Алексеев", "Лебедев", "Семёнов",
            "Егоров", "Павлов", "Козлов", "Степанов", "Николаев"
    };

    private static final String[] GROUPS = {"477", "478", "479", "480", "481"};


    @PostConstruct
    public void generateTestData() {
        Random random = new Random(477); // Фиксированный seed для воспроизводимости

        for (int i = 0; i < 50; i++) {
            String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
            String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
            String group = GROUPS[random.nextInt(GROUPS.length)];
            int course = random.nextInt(4) + 1; // 1-4 курс

            students.add(new Student(idCounter.getAndIncrement(),
                    firstName + " " + lastName, group, course));
        }

        System.out.println("Сгенерировано " + students.size() + " тестовых студентов");
    }


    public Map<String, Object> getAllStudents(String groupFilter, String search,
                                              String sort, int limit, int offset) {


        List<Student> filtered = students.stream()
                .filter(s -> groupFilter == null || groupFilter.isBlank() ||
                        s.getGroup().equalsIgnoreCase(groupFilter))
                .collect(Collectors.toList());


        if (search != null && !search.isBlank()) {
            String searchLower = search.toLowerCase();
            filtered = filtered.stream()
                    .filter(s -> s.getName().toLowerCase().contains(searchLower))
                    .collect(Collectors.toList());
        }


        if (sort != null && !sort.isBlank()) {
            boolean ascending = !sort.startsWith("-");
            String field = ascending ? sort : sort.substring(1);

            Comparator<Student> comparator;
            switch (field) {
                case "name":
                    comparator = Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER);
                    break;
                case "course":
                    comparator = Comparator.comparing(Student::getCourse);
                    break;
                case "group":
                    comparator = Comparator.comparing(Student::getGroup);
                    break;
                default:
                    comparator = Comparator.comparing(Student::getId);
            }

            if (!ascending) {
                comparator = comparator.reversed();
            }

            filtered.sort(comparator);
        }


        int total = filtered.size();
        int fromIndex = Math.min(offset, total);
        int toIndex = Math.min(fromIndex + limit, total);
        List<Student> paged = filtered.subList(fromIndex, toIndex);


        Map<String, Object> result = new HashMap<>();
        result.put("data", paged);
        result.put("total", total);
        result.put("limit", limit);
        result.put("offset", offset);

        return result;
    }


    public Student getStudentById(int id) {
        return students.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Student with ID " + id + " not found"));
    }


    public Student createStudent(Student student) {
        if (student.getName() == null || student.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }
        if (student.getGroup() == null || student.getGroup().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Group is required");
        }
        if (student.getCourse() == null || student.getCourse() < 1 || student.getCourse() > 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Course must be between 1 and 6");
        }
        student.setId(idCounter.getAndIncrement());
        students.add(student);
        return student;
    }


    public Student updateStudent(int id, Student updated) {
        Student existing = getStudentById(id);

        if (updated.getName() != null) existing.setName(updated.getName());
        if (updated.getGroup() != null) existing.setGroup(updated.getGroup());
        if (updated.getCourse() != null) existing.setCourse(updated.getCourse());

        return existing;
    }


    public void deleteStudent(int id) {
        Student toRemove = getStudentById(id);
        students.remove(toRemove);
    }
}