package com.example.last_project.controller;

import com.example.last_project.model.Fine;
import com.example.last_project.repository.FineRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/fines")
public class FineRestController {

    private final FineRepository fineRepository;

    public FineRestController(FineRepository fineRepository) {
        this.fineRepository = fineRepository;
    }

    @GetMapping
    public List<Fine> getAll() {
        return fineRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Fine> getById(@PathVariable Long id) {
        Optional<Fine> opt = fineRepository.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(opt.get());
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Fine fine,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        Fine saved = fineRepository.save(fine);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody Fine updated,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        Optional<Fine> opt = fineRepository.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Fine existing = opt.get();
        existing.setAmount(updated.getAmount());
        existing.setPaid(updated.getPaid());
        existing.setLoan(updated.getLoan());

        Fine saved = fineRepository.save(existing);
        return ResponseEntity.ok(saved);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!fineRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        fineRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}