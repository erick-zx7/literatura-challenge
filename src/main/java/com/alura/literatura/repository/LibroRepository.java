package com.alura.literatura.repository;

import com.alura.literatura.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    //Buscar si el libro ya existe en la base de datos
    Optional<Libro> findByTituloContainsIgnoreCase(String titulo);
}
