package com.apiTraining.demo.controller;

import com.apiTraining.demo.model.Book;
import com.apiTraining.demo.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private static final Logger log = LoggerFactory.getLogger(BookController.class);

    private final BookRepository repository;

    public BookController(BookRepository repository) {
        this.repository = repository;
    }

    // TODO 2.1: Add the correct Spring annotation to map HTTP GET requests to this method.
    // The base path /api/v1/books is already configured at the class level.
    public List<Book> getAllBooks() {
        return repository.findAll();
    }

    // TODO 2.2: Add the correct annotation to handle GET /api/v1/books/{id}
    // TODO 2.2: Annotate the id parameter to extract it from the URL path
    // TODO 2.2: Return 404 Not Found if no book exists with that id
    public ResponseEntity<Book> getBookById(Long id) {
        Optional<Book> book = repository.findById(id);
        return null; // TODO 2.2: replace with the correct ResponseEntity for both cases
    }

    // TODO 3.1: Add the correct annotation to handle GET /api/v1/books?genre=...
    // TODO 3.1: Annotate the genre parameter so it reads from the query string
    // TODO 3.1: Make the parameter optional (hint: required = false)
    public List<Book> getBooksByGenre(String genre) {
        if (genre != null) {
            return repository.findByGenre(genre);
        }
        return repository.findAll();
    }

    // TODO 4.1: Add the correct annotation for creating a new resource
    // TODO 4.1: Annotate the book parameter to deserialize the JSON request body
    // TODO 4.1: Return 201 Created with the saved book in the response body
    public ResponseEntity<Book> createBook(Book book) {
        Book saved = repository.save(book);
        return null; // TODO 4.1: replace with the correct ResponseEntity
    }

    // TODO 4.2: Add the correct annotation for updating an existing resource at /api/v1/books/{id}
    // TODO 4.2: Annotate id to extract it from the path; annotate book to read from the request body
    // TODO 4.2: Return 200 with the updated book, or 404 if the book does not exist
    public ResponseEntity<Book> updateBook(Long id, Book book) {
        Optional<Book> updated = repository.update(id, book);
        return null; // TODO 4.2: replace with the correct ResponseEntity for both cases
    }

    // TODO 4.3: Add the correct annotation for deleting a resource at /api/v1/books/{id}
    // TODO 4.3: Annotate id to extract it from the path
    // TODO 4.3: Return 204 No Content — no body
    public ResponseEntity<Void> deleteBook(Long id) {
        repository.delete(id);
        return null; // TODO 4.3: replace with the correct ResponseEntity
    }
}
