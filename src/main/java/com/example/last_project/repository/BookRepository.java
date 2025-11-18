package com.example.last_project.repository;

import com.example.last_project.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Страница не удалённых книг
    Page<Book> findByDeletedFalse(Pageable pageable);

    // Поиск + фильтрация по 3 критериям (название, автор, жанр)
    @Query("SELECT b FROM Book b " +
            "WHERE b.deleted = false " +
            "AND (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
            "AND (:authorId IS NULL OR b.author.id = :authorId) " +
            "AND (:genreId IS NULL OR b.genre.id = :genreId)")
    Page<Book> search(
            @Param("title") String title,
            @Param("authorId") Long authorId,
            @Param("genreId") Long genreId,
            Pageable pageable
    );
}