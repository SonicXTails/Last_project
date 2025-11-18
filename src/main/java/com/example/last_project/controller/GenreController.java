package com.example.last_project.controller;

import com.example.last_project.model.Genre;
import com.example.last_project.repository.GenreRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Optional;

@Controller
@RequestMapping("/admin/genres")
public class GenreController {

    private final GenreRepository genreRepository;

    public GenreController(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("genres", genreRepository.findAll());
        return "genres-list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("genre", new Genre());
        return "genres-form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("genre") Genre genre,
                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "genres-form";
        }
        genreRepository.save(genre);
        return "redirect:/admin/genres";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Optional<Genre> opt = genreRepository.findById(id);
        if (!opt.isPresent()) {
            return "redirect:/admin/genres";
        }
        model.addAttribute("genre", opt.get());
        return "genres-form";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("genre") Genre genre,
                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "genres-form";
        }
        genre.setId(id);
        genreRepository.save(genre);
        return "redirect:/admin/genres";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        genreRepository.deleteById(id);
        return "redirect:/admin/genres";
    }
}