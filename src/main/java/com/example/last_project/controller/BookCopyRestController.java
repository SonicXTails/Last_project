package com.example.last_project.controller;

import com.example.last_project.model.Book;
import com.example.last_project.model.BookCopy;
import com.example.last_project.repository.BookCopyRepository;
import com.example.last_project.repository.BookRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/book-copies")
public class BookCopyRestController {

    private final BookCopyRepository bookCopyRepository;
    private final BookRepository bookRepository;

    public BookCopyRestController(BookCopyRepository bookCopyRepository,
                                  BookRepository bookRepository) {
        this.bookCopyRepository = bookCopyRepository;
        this.bookRepository = bookRepository;
    }

    @GetMapping
    public List<BookCopy> getAll() {
        return bookCopyRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookCopy> getById(@PathVariable Long id) {
        Optional<BookCopy> opt = bookCopyRepository.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(opt.get());
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody BookCopy copy,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        // Подтягиваем книгу по id, если пришла в JSON только с id
        if (copy.getBook() != null && copy.getBook().getId() != null) {
            Book book = bookRepository.findById(copy.getBook().getId())
                    .orElse(null);
            if (book == null) {
                return ResponseEntity.badRequest().body("Книга не найдена");
            }
            copy.setBook(book);
        }

        BookCopy saved = bookCopyRepository.save(copy);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody BookCopy updated,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        Optional<BookCopy> opt = bookCopyRepository.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        BookCopy existing = opt.get();
        existing.setInventoryNumber(updated.getInventoryNumber());
        existing.setStatus(updated.getStatus());

        if (updated.getBook() != null && updated.getBook().getId() != null) {
            Book book = bookRepository.findById(updated.getBook().getId())
                    .orElse(null);
            if (book == null) {
                return ResponseEntity.badRequest().body("Книга не найдена");
            }
            existing.setBook(book);
        }

        BookCopy saved = bookCopyRepository.save(existing);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!bookCopyRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        bookCopyRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}