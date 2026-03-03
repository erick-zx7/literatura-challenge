package com.alura.literatura.repository;

import com.alura.literatura.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    //Buscar si el libro ya existe en la base de datos
    Optional<Libro> findByTituloContainsIgnoreCase(String titulo);

    //Buscar libros por idioma
    List<Libro> findByIdioma(String idioma);

    //Buscar los 10 libros más descargados
    List<Libro> findTop10ByOrderByNumeroDeDescargasDesc();
}
