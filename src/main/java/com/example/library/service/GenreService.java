package com.example.library.service;

import com.example.library.dto.request.GenreCreateRequest; // New import
import com.example.library.dto.request.GenreUpdateRequest; // New import
import com.example.library.dto.response.GenreResponse;    // New import
import com.example.library.exception.DuplicateEntryException; // Custom exception
import com.example.library.exception.ResourceNotFoundException; // Custom exception

import com.example.library.model.Genre;
import com.example.library.repository.BookRepository;
import com.example.library.repository.GenreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors; // For stream operations

@Service
public class GenreService {

    private final GenreRepository genreRepository;
    @Autowired
    private final BookRepository bookRepository;

    public GenreService(GenreRepository genreRepository, BookRepository bookRepository) {
        this.genreRepository = genreRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<GenreResponse> getAllGenres() {
        return genreRepository.findAll().stream()
                .map(this::convertToGenreResponse) // Convert each Genre entity to GenreResponse DTO
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<GenreResponse> getGenreById(Long id) {
        return genreRepository.findById(id)
                .map(this::convertToGenreResponse); // Convert to DTO if found
    }

    @Transactional
    public GenreResponse createGenre(GenreCreateRequest request) {
        // Business Rule: Genre names should be unique.
        if (genreRepository.findByNameIgnoreCase(request.getName()).isPresent()) {
            throw new DuplicateEntryException("Genre with name '" + request.getName() + "' already exists.");
        }

        // Convert DTO to Entity
        Genre genre = new Genre();
        genre.setName(request.getName());

        Genre savedGenre = genreRepository.save(genre);
        return convertToGenreResponse(savedGenre); // Convert saved entity to response DTO
    }

    @Transactional
    public GenreResponse updateGenre(Long id, GenreUpdateRequest request) {
        Genre existingGenre = genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre not found with ID: " + id));

        // Business Rule: Check for name uniqueness if name is being changed
        if (!existingGenre.getName().equalsIgnoreCase(request.getName()) &&
                genreRepository.findByNameIgnoreCase(request.getName()).isPresent()) {
            throw new DuplicateEntryException("Updated genre name '" + request.getName() + "' already exists for another genre.");
        }

        existingGenre.setName(request.getName()); // Update the name
        // Add other fields if your Genre entity has more properties to update.

        Genre updatedGenre = genreRepository.save(existingGenre);
        return convertToGenreResponse(updatedGenre); // Convert updated entity to response DTO
    }

    @Transactional
    public void deleteGenre(Long id) {
        // Business Rule: Check if the genre exists before attempting deletion.
        Genre genreToDelete = genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre not found with ID: " + id));

        if (bookRepository.existsByGenresContains(genreToDelete)) { // Assuming a method like this exists
             throw new IllegalStateException("Cannot delete genre '" + genreToDelete.getName() + "' as it is associated with existing books.");
         }

        genreRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<GenreResponse> getGenreByName(String name) {
        return genreRepository.findByNameIgnoreCase(name)
                .map(this::convertToGenreResponse); // Convert to DTO if found
    }

    private GenreResponse convertToGenreResponse(Genre genre) {
        return new GenreResponse(genre.getId(), genre.getName());
    }
}
