package com.apiTraining.demo.repository;

import com.apiTraining.demo.model.Book;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class BookRepository {

    private final Map<Long, Book> store = new HashMap<>();
    private final AtomicLong idSequence = new AtomicLong(3);

    public BookRepository() {
        store.put(1L, new Book(1L, "The Pragmatic Programmer", "David Thomas", "technology"));
        store.put(2L, new Book(2L, "Dune", "Frank Herbert", "sci-fi"));
        store.put(3L, new Book(3L, "Clean Code", "Robert C. Martin", "technology"));
    }

    public List<Book> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Book> findByGenre(String genre) {
        return store.values().stream()
                .filter(b -> genre.equalsIgnoreCase(b.getGenre()))
                .toList();
    }

    public Book save(Book book) {
        long id = idSequence.incrementAndGet();
        book.setId(id);
        store.put(id, book);
        return book;
    }

    public Optional<Book> update(Long id, Book book) {
        if (!store.containsKey(id)) {
            return Optional.empty();
        }
        book.setId(id);
        store.put(id, book);
        return Optional.of(book);
    }

    public void delete(Long id) {
        store.remove(id);
    }
}
