package com.example.last_project.controller;

import com.example.last_project.model.Book;
import com.example.last_project.repository.AuthorRepository;
import com.example.last_project.repository.GenreRepository;
import com.example.last_project.service.BookApiClient;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@Controller
@RequestMapping("/admin/books")
public class BookAdminController {

    private final BookApiClient bookApiClient;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    public BookAdminController(BookApiClient bookApiClient,
                               AuthorRepository authorRepository,
                               GenreRepository genreRepository) {
        this.bookApiClient = bookApiClient;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
    }

    @GetMapping
    public String listBooks(Model model,
                            @RequestParam(value = "page", defaultValue = "0") int page,
                            @RequestParam(value = "size", defaultValue = "10") int size,
                            @RequestParam(value = "sort", defaultValue = "title") String sort,
                            @RequestParam(value = "dir", defaultValue = "asc") String dir,
                            @RequestParam(value = "title", required = false) String title,
                            @RequestParam(value = "authorId", required = false) Long authorId,
                            @RequestParam(value = "genreId", required = false) Long genreId) {

        List<Book> all = bookApiClient.getAllBooks();

        // фильтрация по 3 критериям
        List<Book> filtered = new ArrayList<Book>();
        for (Book b : all) {
            if (title != null && !title.trim().isEmpty()) {
                if (b.getTitle() == null ||
                        !b.getTitle().toLowerCase().contains(title.trim().toLowerCase())) {
                    continue;
                }
            }
            if (authorId != null && authorId > 0) {
                if (b.getAuthor() == null ||
                        b.getAuthor().getId() == null ||
                        !authorId.equals(b.getAuthor().getId())) {
                    continue;
                }
            }
            if (genreId != null && genreId > 0) {
                if (b.getGenre() == null ||
                        b.getGenre().getId() == null ||
                        !genreId.equals(b.getGenre().getId())) {
                    continue;
                }
            }
            filtered.add(b);
        }

        // сортировка
        Comparator<Book> comparator;
        if ("year".equalsIgnoreCase(sort)) {
            comparator = new Comparator<Book>() {
                @Override
                public int compare(Book o1, Book o2) {
                    Integer y1 = o1.getYear();
                    Integer y2 = o2.getYear();
                    if (y1 == null && y2 == null) return 0;
                    if (y1 == null) return -1;
                    if (y2 == null) return 1;
                    return y1.compareTo(y2);
                }
            };
        } else {
            comparator = new Comparator<Book>() {
                @Override
                public int compare(Book o1, Book o2) {
                    String s1 = o1.getTitle();
                    String s2 = o2.getTitle();
                    if (s1 == null && s2 == null) return 0;
                    if (s1 == null) return -1;
                    if (s2 == null) return 1;
                    return s1.compareToIgnoreCase(s2);
                }
            };
        }
        if ("desc".equalsIgnoreCase(dir)) {
            comparator = Collections.reverseOrder(comparator);
        }
        Collections.sort(filtered, comparator);

        // пагинация (минимум 10 элементов)
        if (size < 10) size = 10;
        int total = filtered.size();
        int fromIndex = page * size;
        if (fromIndex > total) fromIndex = total;
        int toIndex = fromIndex + size;
        if (toIndex > total) toIndex = total;
        List<Book> pageContent = filtered.subList(fromIndex, toIndex);

        Pageable pageable = PageRequest.of(page, size,
                "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC,
                sort);
        Page<Book> pageResult = new PageImpl<Book>(pageContent, pageable, total);

        model.addAttribute("page", pageResult);
        model.addAttribute("books", pageContent);
        model.addAttribute("authors", authorRepository.findAll());
        model.addAttribute("genres", genreRepository.findAll());

        model.addAttribute("titleFilter", title);
        model.addAttribute("authorFilter", authorId);
        model.addAttribute("genreFilter", genreId);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);

        return "books-list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("authors", authorRepository.findAll());
        model.addAttribute("genres", genreRepository.findAll());
        return "books-form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("book") Book book,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("authors", authorRepository.findAll());
            model.addAttribute("genres", genreRepository.findAll());
            return "books-form";
        }
        book.setDeleted(false);
        bookApiClient.createBook(book);
        return "redirect:/admin/books";
    }


    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Book book = bookApiClient.getBook(id);
        if (book == null) {
            return "redirect:/admin/books";
        }
        model.addAttribute("book", book);
        model.addAttribute("authors", authorRepository.findAll());
        model.addAttribute("genres", genreRepository.findAll());
        return "books-form";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("book") Book book,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("authors", authorRepository.findAll());
            model.addAttribute("genres", genreRepository.findAll());
            return "books-form";
        }
        book.setId(id);
        Book existing = bookApiClient.getBook(id);
        if (existing != null) {
            book.setDeleted(existing.isDeleted());
        }
        bookApiClient.updateBook(id, book);
        return "redirect:/admin/books";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        bookApiClient.deleteBook(id);
        return "redirect:/admin/books";
    }

    @PostMapping("/soft-delete/{id}")
    public String softDelete(@PathVariable Long id) {
        bookApiClient.softDeleteBook(id);
        return "redirect:/admin/books";
    }

    @PostMapping("/soft-delete")
    public String softDeleteMany(@RequestParam("ids") List<Long> ids) {
        bookApiClient.softDeleteMany(ids);
        return "redirect:/admin/books";
    }

    @PostMapping("/delete")
    public String deleteMany(@RequestParam("ids") List<Long> ids) {
        bookApiClient.deleteMany(ids);
        return "redirect:/admin/books";
    }
}