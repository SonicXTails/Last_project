package com.example.last_project.controller;

import com.example.last_project.model.Author;
import com.example.last_project.repository.AuthorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Optional;

@Controller
@RequestMapping("/admin/authors")
public class AuthorController {

    private final AuthorRepository authorRepository;

    public AuthorController(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("authors", authorRepository.findAll());
        return "authors-list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("author", new Author());
        return "authors-form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("author") Author author,
                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "authors-form";
        }
        authorRepository.save(author);
        return "redirect:/admin/authors";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Optional<Author> opt = authorRepository.findById(id);
        if (!opt.isPresent()) {
            return "redirect:/admin/authors";
        }
        model.addAttribute("author", opt.get());
        return "authors-form";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("author") Author author,
                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "authors-form";
        }
        author.setId(id);
        authorRepository.save(author);
        return "redirect:/admin/authors";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        authorRepository.deleteById(id);
        return "redirect:/admin/authors";
    }
}