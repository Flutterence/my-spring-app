package com.example.TestHelllo.controllers;

import com.example.TestHelllo.models.Book;
import com.example.TestHelllo.services.BookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }



    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        return bookService.getStats();
    }


    @GetMapping("/search")
    public List<Book> searchBooks(@RequestParam(required = false) String author) {
        return bookService.getAllBooks(author, null, null, null, null, null, 100, 1)
                .values().stream()
                .filter(v -> v instanceof List)
                .map(v -> (List<Book>) v)
                .findFirst()
                .orElse(List.of());
    }


    @GetMapping
    public Map<String, Object> getAllBooks(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "1") int page) {

        return bookService.getAllBooks(author, year, yearFrom, yearTo, search, sort, limit, page);
    }


    @GetMapping("/{id}")
    public Book getBookById(@PathVariable int id) {
        return bookService.getBookById(id);
    }


    @PostMapping
    public Book createBook(@RequestBody Book book) {
        return bookService.createBook(book);
    }


    @PutMapping("/{id}")
    public Book updateBook(@PathVariable int id, @RequestBody Book book) {
        return bookService.updateBook(id, book);
    }


    @DeleteMapping("/{id}")
    public String deleteBook(@PathVariable int id) {
        bookService.deleteBook(id);
        return "Книга с ID " + id + " успешно удалена";
    }
}