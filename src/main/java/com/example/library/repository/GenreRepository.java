package com.example.library.repository;

import com.example.library.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GenreRepository extends JpaRepository<Genre, Long> {
    // Remember Genre ID is Integer
    // Custom query methods:
    Optional<Genre> findByName(String name);

    Optional<Genre> findByNameIgnoreCase(String name);
}