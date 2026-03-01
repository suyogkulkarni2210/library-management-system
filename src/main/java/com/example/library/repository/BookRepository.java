package com.example.library.repository;

import com.example.library.model.Book;
import com.example.library.model.Genre;
import org.springframework.data.domain.Page; // NEW: Import Spring's Page interface
import org.springframework.data.domain.Pageable; // NEW: Import Spring's Pageable interface
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional; // Keep existing imports

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findById(Long id);

    Optional<Book> findByIsbn(String isbn);

    Page<Book> findAll(Pageable pageable);

    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);

    // Keep existing methods that don't return lists or don't need pagination:
    boolean existsByGenresContains(Genre genre);
    // Add any other specific find methods that return single entities or don't involve pagination here.
}
