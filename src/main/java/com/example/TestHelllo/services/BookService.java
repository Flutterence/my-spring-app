package com.example.TestHelllo.services;

import com.example.TestHelllo.models.Book;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.annotation.PostConstruct;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final List<Book> books = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);
    private final String logFile = "D:/Development/Java/my-spring-app-main/book_operations.log";
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @PostConstruct
    public void generateTestData() {
        books.add(new Book(idCounter.getAndIncrement(), "Война и мир", "Толстой", 1869, "роман"));
        books.add(new Book(idCounter.getAndIncrement(), "Анна Каренина", "Толстой", 1877, "роман"));
        books.add(new Book(idCounter.getAndIncrement(), "Преступление и наказание", "Достоевский", 1866, "роман"));
        books.add(new Book(idCounter.getAndIncrement(), "Братья Карамазовы", "Достоевский", 1880, "роман"));
        books.add(new Book(idCounter.getAndIncrement(), "Мастер и Маргарита", "Булгаков", 1967, "роман"));
        books.add(new Book(idCounter.getAndIncrement(), "Собачье сердце", "Булгаков", 1925, "повесть"));
        books.add(new Book(idCounter.getAndIncrement(), "1984", "Оруэлл", 1949, "антиутопия"));
        books.add(new Book(idCounter.getAndIncrement(), "Скотный двор", "Оруэлл", 1945, "антиутопия"));
        books.add(new Book(idCounter.getAndIncrement(), "Гарри Поттер и философский камень", "Роулинг", 1997, "фэнтези"));
        books.add(new Book(idCounter.getAndIncrement(), "Гарри Поттер и тайная комната", "Роулинг", 1998, "фэнтези"));

        System.out.println("Сгенерировано " + books.size() + " тестовых книг");
    }


    private void logOperation(String operation, String details) {
        String timestamp = LocalDateTime.now().format(formatter);
        String message = String.format("[%s] %s: %s%n", timestamp, operation, details);
        try (FileWriter fw = new FileWriter(logFile, true)) {
            fw.write(message);
        } catch (IOException e) {
            System.err.println("Ошибка записи в лог: " + e.getMessage());
        }
    }


    public Map<String, Object> getAllBooks(String author, Integer year,
                                           Integer yearFrom, Integer yearTo,
                                           String search, String sort,
                                           int limit, int page) {

        List<Book> filtered = new ArrayList<>(books);


        if (author != null && !author.isBlank()) {
            String authorLower = author.toLowerCase();
            filtered = filtered.stream()
                    .filter(b -> b.getAuthor() != null && b.getAuthor().toLowerCase().contains(authorLower))
                    .collect(Collectors.toList());
        }


        if (year != null) {
            final Integer yearFilter = year;
            filtered = filtered.stream()
                    .filter(b -> b.getYear() != null && b.getYear().equals(yearFilter))
                    .collect(Collectors.toList());
        }

        // 3. Фильтрация по диапазону лет
        if (yearFrom != null || yearTo != null) {
            filtered = filtered.stream()
                    .filter(b -> {
                        if (b.getYear() == null) return false;
                        if (yearFrom != null && b.getYear() < yearFrom) return false;
                        if (yearTo != null && b.getYear() > yearTo) return false;
                        return true;
                    })
                    .collect(Collectors.toList());
        }


        if (search != null && !search.isBlank()) {
            String searchLower = search.toLowerCase();
            filtered = filtered.stream()
                    .filter(b ->
                            (b.getTitle() != null && b.getTitle().toLowerCase().contains(searchLower)) ||
                                    (b.getAuthor() != null && b.getAuthor().toLowerCase().contains(searchLower)))
                    .collect(Collectors.toList());
        }


        if (sort != null && !sort.isBlank()) {
            boolean ascending = !sort.startsWith("-");
            String field = ascending ? sort : sort.substring(1);

            Comparator<Book> comparator;
            switch (field) {
                case "title":
                    comparator = Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER);
                    break;
                case "author":
                    comparator = Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER);
                    break;
                case "year":
                    comparator = Comparator.comparing(Book::getYear);
                    break;
                case "genre":
                    comparator = Comparator.comparing(Book::getGenre, String.CASE_INSENSITIVE_ORDER);
                    break;
                default:
                    comparator = Comparator.comparing(Book::getId);
            }

            if (!ascending) {
                comparator = comparator.reversed();
            }
            filtered.sort(comparator);
        }


        int total = filtered.size();
        int totalPages = (int) Math.ceil((double) total / limit);
        int safePage = Math.max(1, Math.min(page, totalPages > 0 ? totalPages : 1));
        int fromIndex = (safePage - 1) * limit;
        int toIndex = Math.min(fromIndex + limit, total);
        List<Book> paged = fromIndex < total ? filtered.subList(fromIndex, toIndex) : Collections.emptyList();

        Map<String, Object> result = new HashMap<>();
        result.put("data", paged);
        result.put("total", total);
        result.put("page", safePage);
        result.put("limit", limit);
        result.put("totalPages", totalPages);

        logOperation("GET /api/books",
                String.format("author=%s, year=%s, yearFrom=%s, yearTo=%s, search=%s, sort=%s, page=%d, limit=%d → найдено %d",
                        author, year, yearFrom, yearTo, search, sort, safePage, limit, total));

        return result;
    }


    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();


        stats.put("totalBooks", books.size());


        Map<String, Long> byAuthor = books.stream()
                .filter(b -> b.getAuthor() != null)
                .collect(Collectors.groupingBy(Book::getAuthor, Collectors.counting()));
        stats.put("booksByAuthor", byAuthor);


        OptionalInt minYear = books.stream()
                .filter(b -> b.getYear() != null)
                .mapToInt(Book::getYear).min();
        OptionalInt maxYear = books.stream()
                .filter(b -> b.getYear() != null)
                .mapToInt(Book::getYear).max();
        stats.put("oldestYear", minYear.orElse(0));
        stats.put("newestYear", maxYear.orElse(0));


        Map<String, Long> byGenre = books.stream()
                .filter(b -> b.getGenre() != null)
                .collect(Collectors.groupingBy(Book::getGenre, Collectors.counting()));
        stats.put("booksByGenre", byGenre);

        logOperation("GET /api/books/stats", "Получена статистика");

        return stats;
    }

    public Book getBookById(int id) {
        return books.stream()
                .filter(b -> b.getId() != null && b.getId() == id)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Книга с ID " + id + " не найдена"));
    }


    public Book createBook(Book book) {
        // Валидация
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Название книги обязательно");
        }
        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Автор обязателен");
        }
        if (book.getYear() == null || book.getYear() < 1000 || book.getYear() > 2100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Год должен быть от 1000 до 2100");
        }


        boolean duplicate = books.stream().anyMatch(b ->
                b.getTitle() != null && b.getTitle().equalsIgnoreCase(book.getTitle()) &&
                        b.getAuthor() != null && b.getAuthor().equalsIgnoreCase(book.getAuthor()));
        if (duplicate) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Книга '" + book.getTitle() + "' автора " + book.getAuthor() + " уже существует");
        }

        book.setId(idCounter.getAndIncrement());
        books.add(book);

        logOperation("POST /api/books",
                String.format("Создана книга: '%s' (%s, %d)", book.getTitle(), book.getAuthor(), book.getYear()));

        return book;
    }


    public Book updateBook(int id, Book updatedBook) {
        Book existingBook = getBookById(id);

        if (updatedBook.getTitle() != null) existingBook.setTitle(updatedBook.getTitle());
        if (updatedBook.getAuthor() != null) existingBook.setAuthor(updatedBook.getAuthor());
        if (updatedBook.getYear() != null) existingBook.setYear(updatedBook.getYear());
        if (updatedBook.getGenre() != null) existingBook.setGenre(updatedBook.getGenre());

        logOperation("PUT /api/books/" + id, "Обновлена книга: " + existingBook.getTitle());

        return existingBook;
    }


    public void deleteBook(int id) {
        Book bookToRemove = getBookById(id);
        books.remove(bookToRemove);

        logOperation("DELETE /api/books/" + id, "Удалена книга: " + bookToRemove.getTitle());
    }
}