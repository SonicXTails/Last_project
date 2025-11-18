package com.example.last_project.controller;

import com.example.last_project.model.Author;
import com.example.last_project.model.Book;
import com.example.last_project.model.Genre;
import com.example.last_project.repository.AuthorRepository;
import com.example.last_project.repository.BookRepository;
import com.example.last_project.repository.GenreRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/books")
public class BookRestController {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    public BookRestController(BookRepository bookRepository,
                              AuthorRepository authorRepository,
                              GenreRepository genreRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
    }

    @GetMapping
    public List<Book> getAll() {
        return bookRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable Long id) {
        Optional<Book> opt = bookRepository.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(opt.get());
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Book book,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        // Автор
        if (book.getAuthor() != null && book.getAuthor().getId() != null) {
            Author author = authorRepository.findById(book.getAuthor().getId())
                    .orElse(null);
            if (author == null) {
                return ResponseEntity.badRequest().body("Автор не найден");
            }
            book.setAuthor(author);
        }

        // Жанр
        if (book.getGenre() != null && book.getGenre().getId() != null) {
            Genre genre = genreRepository.findById(book.getGenre().getId())
                    .orElse(null);
            if (genre == null) {
                return ResponseEntity.badRequest().body("Жанр не найден");
            }
            book.setGenre(genre);
        }

        book.setDeleted(false);

        Book saved = bookRepository.save(book);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody Book updated,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        Optional<Book> opt = bookRepository.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Book existing = opt.get();
        existing.setTitle(updated.getTitle());
        existing.setIsbn(updated.getIsbn());
        existing.setYear(updated.getYear());

        if (updated.getAuthor() != null && updated.getAuthor().getId() != null) {
            Author author = authorRepository.findById(updated.getAuthor().getId())
                    .orElse(null);
            if (author == null) {
                return ResponseEntity.badRequest().body("Автор не найден");
            }
            existing.setAuthor(author);
        }

        if (updated.getGenre() != null && updated.getGenre().getId() != null) {
            Genre genre = genreRepository.findById(updated.getGenre().getId())
                    .orElse(null);
            if (genre == null) {
                return ResponseEntity.badRequest().body("Жанр не найден");
            }
            existing.setGenre(genre);
        }

        // deleted не трогаем
        Book saved = bookRepository.save(existing);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!bookRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        bookRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}