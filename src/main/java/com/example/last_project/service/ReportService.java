package com.example.last_project.service;

import com.example.last_project.repository.BookRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class ReportService {

    private final BookRepository bookRepository;

    public ReportService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Async
    public CompletableFuture<String> generateSummary() {
        long count = bookRepository.count();

        StringBuilder sb = new StringBuilder();
        sb.append("Всего книг в каталоге: ").append(count).append(".");

        // эмуляция долгой операции
        try {
            Thread.sleep(2000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return CompletableFuture.completedFuture(sb.toString());
    }
}