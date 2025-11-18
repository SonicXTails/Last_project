package com.example.last_project.controller;

import com.example.last_project.model.Fine;
import com.example.last_project.model.Loan;
import com.example.last_project.model.User;
import com.example.last_project.repository.FineRepository;
import com.example.last_project.repository.LoanRepository;
import com.example.last_project.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/reader")
public class ReaderController {

    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;

    public ReaderController(UserRepository userRepository,
                            LoanRepository loanRepository,
                            FineRepository fineRepository) {
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
    }

    @GetMapping
    public String readerHome(Authentication authentication, Model model) {
        // если по какой-то причине не залогинен — отправим на логин
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        Optional<User> optUser = userRepository.findByUsername(username);

        if (optUser.isPresent()) {
            User user = optUser.get();
            model.addAttribute("user", user);

            // активные выдачи пользователя
            List<Loan> userLoans = loanRepository.findByUserAndDeletedFalse(user);
            model.addAttribute("userLoans", userLoans);

            // штрафы по его выдачам
            List<Fine> userFines = fineRepository.findByLoanUser(user);
            model.addAttribute("userFines", userFines);
        }

        // имя шаблона: src/main/resources/templates/reader.html
        return "reader";
    }
}