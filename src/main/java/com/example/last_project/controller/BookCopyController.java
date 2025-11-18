package com.example.last_project.controller;

import com.example.last_project.model.Book;
import com.example.last_project.model.BookCopy;
import com.example.last_project.repository.BookCopyRepository;
import com.example.last_project.repository.BookRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Optional;

@Controller
@RequestMapping("/admin/copies")
public class BookCopyController {

    private final BookCopyRepository copyRepository;
    private final BookRepository bookRepository;

    public BookCopyController(BookCopyRepository copyRepository,
                              BookRepository bookRepository) {
        this.copyRepository = copyRepository;
        this.bookRepository = bookRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("copies", copyRepository.findAll());
        return "copies-list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("copy", new BookCopy());
        model.addAttribute("books", bookRepository.findAll());
        return "copies-form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("copy") BookCopy copy,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("books", bookRepository.findAll());
            return "copies-form";
        }
        copyRepository.save(copy);
        return "redirect:/admin/copies";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<BookCopy> opt = copyRepository.findById(id);
        if (!opt.isPresent()) {
            return "redirect:/admin/copies";
        }
        model.addAttribute("copy", opt.get());
        model.addAttribute("books", bookRepository.findAll());
        return "copies-form";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("copy") BookCopy copy,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("books", bookRepository.findAll());
            return "copies-form";
        }
        copy.setId(id);
        copyRepository.save(copy);
        return "redirect:/admin/copies";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        copyRepository.deleteById(id);
        return "redirect:/admin/copies";
    }
}