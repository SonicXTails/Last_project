package com.example.last_project.controller;

import com.example.last_project.model.Loan;
import com.example.last_project.repository.LoanRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/loans")
public class LoanRestController {

    private final LoanRepository loanRepository;

    public LoanRestController(LoanRepository loanRepository) {
        this.loanRepository = loanRepository;
    }

    // Получить все выдачи
    @GetMapping
    public List<Loan> getAll() {
        return loanRepository.findAll();
    }

    // Получить выдачу по id
    @GetMapping("/{id}")
    public ResponseEntity<Loan> getById(@PathVariable Long id) {
        Optional<Loan> opt = loanRepository.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(opt.get());
    }

    // Создать выдачу
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Loan loan,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        // по умолчанию считаем, что deleted = false
        loan.setDeleted(false);
        Loan saved = loanRepository.save(loan);
        return ResponseEntity.ok(saved);
    }

    // Обновить выдачу
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody Loan updated,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        Optional<Loan> opt = loanRepository.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Loan existing = opt.get();

        // копируем нужные поля из updated в existing
        existing.setStartDate(updated.getStartDate());
        existing.setDueDate(updated.getDueDate());
        existing.setReturnDate(updated.getReturnDate());
        existing.setCopy(updated.getCopy());
        existing.setUser(updated.getUser());
        // флаг deleted тут можно не трогать, если ты управляешь им отдельно

        Loan saved = loanRepository.save(existing);
        return ResponseEntity.ok(saved);
    }

    // Физическое удаление
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!loanRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        loanRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}