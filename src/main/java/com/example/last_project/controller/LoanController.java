package com.example.last_project.controller;

import com.example.last_project.model.BookCopy;
import com.example.last_project.model.Loan;
import com.example.last_project.model.User;
import com.example.last_project.repository.BookCopyRepository;
import com.example.last_project.repository.LoanRepository;
import com.example.last_project.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Optional;

@Controller
@RequestMapping("/admin/loans")
public class LoanController {

    private final LoanRepository loanRepository;
    private final BookCopyRepository copyRepository;
    private final UserRepository userRepository;

    public LoanController(LoanRepository loanRepository,
                          BookCopyRepository copyRepository,
                          UserRepository userRepository) {
        this.loanRepository = loanRepository;
        this.copyRepository = copyRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("loans", loanRepository.findAll());
        return "loans-list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("loan", new Loan());
        model.addAttribute("copies", copyRepository.findAll());
        model.addAttribute("users", userRepository.findAll());
        return "loans-form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("loan") Loan loan,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("copies", copyRepository.findAll());
            model.addAttribute("users", userRepository.findAll());
            return "loans-form";
        }
        loanRepository.save(loan);
        return "redirect:/admin/loans";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Loan> opt = loanRepository.findById(id);
        if (!opt.isPresent()) {
            return "redirect:/admin/loans";
        }
        model.addAttribute("loan", opt.get());
        model.addAttribute("copies", copyRepository.findAll());
        model.addAttribute("users", userRepository.findAll());
        return "loans-form";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("loan") Loan loan,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("copies", copyRepository.findAll());
            model.addAttribute("users", userRepository.findAll());
            return "loans-form";
        }
        loan.setId(id);
        loanRepository.save(loan);
        return "redirect:/admin/loans";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        loanRepository.deleteById(id);
        return "redirect:/admin/loans";
    }
}