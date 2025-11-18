package com.example.last_project.repository;

import com.example.last_project.model.Loan;
import com.example.last_project.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByUserAndDeletedFalse(User user);
}