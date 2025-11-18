package com.example.last_project.config;

import com.example.last_project.model.*;
import com.example.last_project.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(RoleRepository roleRepository,
                                      UserRepository userRepository,
                                      AuthorRepository authorRepository,
                                      GenreRepository genreRepository,
                                      BookRepository bookRepository,
                                      BookCopyRepository bookCopyRepository,
                                      LoanRepository loanRepository,
                                      FineRepository fineRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {

            // ================== РОЛИ ==================
            Role adminRole = getOrCreateRole(roleRepository, "ADMIN");
            Role librarianRole = getOrCreateRole(roleRepository, "LIBRARIAN");
            Role readerRole = getOrCreateRole(roleRepository, "READER");

            // ================== ПОЛЬЗОВАТЕЛИ ==================

            // --- Администратор: administrator / werawera00 ---
            User admin = userRepository.findByUsername("administrator")
                    .orElseGet(User::new);
            admin.setUsername("administrator");
            admin.setPassword(passwordEncoder.encode("werawera00")); // всегда перехэшируем
            admin.setFullName("Системный администратор");
            admin.setEmail("administrator@example.com");
            admin.setActive(true);
            admin.setRoles(new HashSet<>(Collections.singletonList(adminRole)));
            admin = userRepository.save(admin);

            // --- Библиотекарь: lib / lib12345 ---
            User librarian = userRepository.findByUsername("lib")
                    .orElseGet(User::new);
            librarian.setUsername("lib");
            librarian.setPassword(passwordEncoder.encode("lib12345"));
            librarian.setFullName("Библиотекарь");
            librarian.setEmail("lib@example.com");
            librarian.setActive(true);
            librarian.setRoles(new HashSet<>(Collections.singletonList(librarianRole)));
            librarian = userRepository.save(librarian);

            // --- Читатель: reader / reader123 ---
            User reader = userRepository.findByUsername("reader")
                    .orElseGet(User::new);
            reader.setUsername("reader");
            reader.setPassword(passwordEncoder.encode("reader123"));
            reader.setFullName("Обычный читатель");
            reader.setEmail("reader@example.com");
            reader.setActive(true);
            reader.setRoles(new HashSet<>(Collections.singletonList(readerRole)));
            reader = userRepository.save(reader);

            // ================== АВТОРЫ ==================
            if (authorRepository.count() == 0) {
                Author a1 = new Author();
                a1.setName("Фёдор Достоевский");
                authorRepository.save(a1);

                Author a2 = new Author();
                a2.setName("Лев Толстой");
                authorRepository.save(a2);

                Author a3 = new Author();
                a3.setName("Джордж Оруэлл");
                authorRepository.save(a3);

                Author a4 = new Author();
                a4.setName("Рей Брэдбери");
                authorRepository.save(a4);
            }

            List<Author> authors = authorRepository.findAll();
            if (authors.isEmpty()) {
                // на всякий случай, чтобы дальше код не упал
                return;
            }

            // ================== ЖАНРЫ ==================
            if (genreRepository.count() == 0) {
                Genre g1 = new Genre();
                g1.setName("Роман");
                genreRepository.save(g1);

                Genre g2 = new Genre();
                g2.setName("Фантастика");
                genreRepository.save(g2);

                Genre g3 = new Genre();
                g3.setName("Антиутопия");
                genreRepository.save(g3);

                Genre g4 = new Genre();
                g4.setName("Детектив");
                genreRepository.save(g4);
            }

            List<Genre> genres = genreRepository.findAll();
            if (genres.isEmpty()) {
                return;
            }

            // ================== КНИГИ ==================
            if (bookRepository.count() == 0) {
                Author dost = authors.get(0); // Ф.Достоевский
                Author tolstoy = authors.size() > 1 ? authors.get(1) : authors.get(0);
                Author orwell = authors.size() > 2 ? authors.get(2) : authors.get(0);
                Author bradbury = authors.size() > 3 ? authors.get(3) : authors.get(0);

                Genre roman = genres.get(0);          // Роман
                Genre fantastic = genres.size() > 1 ? genres.get(1) : genres.get(0);
                Genre antiutopia = genres.size() > 2 ? genres.get(2) : genres.get(0);

                Book b1 = new Book();
                b1.setTitle("Преступление и наказание");
                b1.setIsbn("978-5-389-07463-3");
                b1.setYear(1866);
                b1.setAuthor(dost);
                b1.setGenre(roman);
                b1.setDeleted(false);
                bookRepository.save(b1);

                Book b2 = new Book();
                b2.setTitle("Война и мир");
                b2.setIsbn("978-5-389-07464-0");
                b2.setYear(1869);
                b2.setAuthor(tolstoy);
                b2.setGenre(roman);
                b2.setDeleted(false);
                bookRepository.save(b2);

                Book b3 = new Book();
                b3.setTitle("1984");
                b3.setIsbn("978-5-389-07465-7");
                b3.setYear(1949);
                b3.setAuthor(orwell);
                b3.setGenre(antiutopia);
                b3.setDeleted(false);
                bookRepository.save(b3);

                Book b4 = new Book();
                b4.setTitle("451 градус по Фаренгейту");
                b4.setIsbn("978-5-389-07466-4");
                b4.setYear(1953);
                b4.setAuthor(bradbury);
                b4.setGenre(fantastic);
                b4.setDeleted(false);
                bookRepository.save(b4);
            }

            List<Book> books = bookRepository.findAll();
            if (books.isEmpty()) {
                return;
            }

            // ================== ЭКЗЕМПЛЯРЫ КНИГ ==================
            if (bookCopyRepository.count() == 0) {
                int inv = 1;
                for (Book book : books) {
                    // по 2 экземпляра на каждую книгу
                    for (int i = 0; i < 2; i++) {
                        BookCopy copy = new BookCopy();
                        copy.setBook(book);
                        copy.setInventoryNumber(String.format("INV-%03d", inv++));
                        copy.setStatus("AVAILABLE");
                        bookCopyRepository.save(copy);
                    }
                }
            }

            List<BookCopy> copies = bookCopyRepository.findAll();
            if (copies.isEmpty()) {
                return;
            }

            // ================== ВЫДАЧИ (Loan) ==================
            if (loanRepository.count() == 0) {

                // 1) Активная выдача (у пользователя на руках)
                if (!copies.isEmpty()) {
                    BookCopy c1 = copies.get(0);
                    Loan l1 = new Loan();
                    l1.setCopy(c1);
                    l1.setUser(reader);
                    l1.setStartDate(LocalDate.now().minusDays(3));
                    l1.setDueDate(LocalDate.now().plusDays(7));
                    l1.setReturnDate(null);
                    l1.setDeleted(false);
                    loanRepository.save(l1);

                    // пометим экземпляр как выданный
                    c1.setStatus("BORROWED");
                    bookCopyRepository.save(c1);
                }

                // 2) Просроченная выдача (уже вернули, будет штраф)
                if (copies.size() > 1) {
                    BookCopy c2 = copies.get(1);
                    Loan l2 = new Loan();
                    l2.setCopy(c2);
                    l2.setUser(reader);
                    l2.setStartDate(LocalDate.now().minusDays(20));
                    l2.setDueDate(LocalDate.now().minusDays(10));
                    l2.setReturnDate(LocalDate.now().minusDays(5)); // вернули с просрочкой
                    l2.setDeleted(false);
                    loanRepository.save(l2);

                    c2.setStatus("AVAILABLE");
                    bookCopyRepository.save(c2);
                }
            }

            List<Loan> loans = loanRepository.findAll();

            // ================== ШТРАФЫ (Fine) ==================
            if (fineRepository.count() == 0 && !loans.isEmpty()) {

                // найдём "просроченную" выдачу (там где returnDate > dueDate)
                Loan overdue = null;
                for (Loan l : loans) {
                    if (l.getReturnDate() != null &&
                            l.getDueDate() != null &&
                            l.getReturnDate().isAfter(l.getDueDate())) {
                        overdue = l;
                        break;
                    }
                }

                if (overdue != null) {
                    Fine f1 = new Fine();
                    f1.setLoan(overdue);
                    f1.setAmount(new BigDecimal("150.00"));
                    f1.setPaid(false);
                    fineRepository.save(f1);
                }
            }
        };
    }

    private Role getOrCreateRole(RoleRepository roleRepository, String name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new Role(name)));
    }
}
