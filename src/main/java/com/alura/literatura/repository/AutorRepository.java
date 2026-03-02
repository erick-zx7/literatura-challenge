package com.alura.literatura.repository;

import com.alura.literatura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {

    //Buscar si el autor ya existe en la base de datos
    Optional<Autor> findByNombreContainsIgnoreCase(String nombre);
}
