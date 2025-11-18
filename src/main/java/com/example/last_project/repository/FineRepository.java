package com.example.last_project.repository;

import com.example.last_project.model.Fine;
import com.example.last_project.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FineRepository extends JpaRepository<Fine, Long> {
    List<Fine> findByLoanUser(User user);
}