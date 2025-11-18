package com.example.last_project.controller;

import com.example.last_project.model.Fine;
import com.example.last_project.repository.FineRepository;
import com.example.last_project.repository.LoanRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Optional;

@Controller
@RequestMapping("/admin/fines")
public class FineController {

    private final FineRepository fineRepository;
    private final LoanRepository loanRepository;

    public FineController(FineRepository fineRepository,
                          LoanRepository loanRepository) {
        this.fineRepository = fineRepository;
        this.loanRepository = loanRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("fines", fineRepository.findAll());
        return "fines-list"; // твой список штрафов
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("fine", new Fine());
        model.addAttribute("loans", loanRepository.findAll());
        return "fines-form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("fine") Fine fine,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("loans", loanRepository.findAll());
            return "fines-form";
        }
        fineRepository.save(fine);
        return "redirect:/admin/fines";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Fine> opt = fineRepository.findById(id);
        if (!opt.isPresent()) {
            return "redirect:/admin/fines";
        }
        model.addAttribute("fine", opt.get());
        model.addAttribute("loans", loanRepository.findAll());
        return "fines-form";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("fine") Fine fine,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("loans", loanRepository.findAll());
            return "fines-form";
        }
        fine.setId(id);
        fineRepository.save(fine);
        return "redirect:/admin/fines";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        fineRepository.deleteById(id);
        return "redirect:/admin/fines";
    }
}