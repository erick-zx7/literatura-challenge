package com.alura.literatura.principal;

import com.alura.literatura.model.*;
import com.alura.literatura.repository.AutorRepository;
import com.alura.literatura.repository.LibroRepository;
import com.alura.literatura.service.ConsumoAPI;
import com.alura.literatura.service.ConvierteDatos;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Scanner;

@Component
public class Principal {

    private Scanner lectura = new Scanner(System.in);
    private ConsumoAPI consumoApi = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private final String URL_BASE = "https://gutendex.com/books/";

    private LibroRepository libroRepository;
    private AutorRepository autorRepository;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    ***************************************************
                           BIENVENIDO AL CATÁLOGO LITERATURA
                    ***************************************************
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    6 - Generar estadísticas de descargas
                    7 - Top 10 libros más descargados
                    0 - Salir
                    ***************************************************
                    Seleccione una opción:
                    """;
            System.out.println(menu);

            try {
                opcion = Integer.parseInt(lectura.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Opción no válida. Por favor, ingresa un número.");
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroWeb();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosPorAño();
                case 5 -> listarLibrosPorIdioma();
                case 6 -> generarEstadisticasDeDescargas();
                case 7 -> top10LibrosDescargados();
                case 0 -> System.out.println("Cerrando la aplicación...");
                default -> System.out.println("Opción inválida");
            }
        }
    }

    //Buscar Libro
    private void buscarLibroWeb() {
        DatosLibro datos = getDatosLibro();

        if (datos != null) {
            Optional<Libro> libroExistente = libroRepository.findByTituloContainsIgnoreCase(datos.titulo());
            if (libroExistente.isPresent()) {
                System.out.println("El libro ya esta registrado en tu catalogo.");
                return;
            }

            DatosAutor datosAutor = datos.autor().get(0);

            Autor autor = autorRepository.findByNombreContainsIgnoreCase(datosAutor.nombre())
                    .orElseGet(() -> {
                        Autor nuevoAutor = new Autor(datosAutor);
                        return autorRepository.save(nuevoAutor);
                    });

            Libro libro = new Libro(datos);
            libro.setAutor(autor);

            libroRepository.save(libro);
            System.out.println("Libro registrado exitosamente.");
        }
    }

    private DatosLibro getDatosLibro() {
        System.out.println("Ingrese el nombre del libro que desea buscar:");
        var nombreLibro = lectura.nextLine();
        var json = consumoApi.obtenerDatos(URL_BASE + "?search=" + nombreLibro.replace(" ", "%20"));
        var datosBusqueda = conversor.obtenerDatos(json, DatosRespuestaAPI.class);

        return datosBusqueda.resultadoLibros().stream()
                .filter(l -> l.titulo().toUpperCase().contains(nombreLibro.toUpperCase()))
                .findFirst()
                .orElse(null);
    }

    private void listarLibrosRegistrados() { System.out.println("Función aún no implementada."); }
    private void listarAutoresRegistrados() { System.out.println("Función aún no implementada."); }
    private void listarAutoresVivosPorAño() { System.out.println("Función aún no implementada."); }
    private void listarLibrosPorIdioma() { System.out.println("Función aún no implementada."); }
    private void generarEstadisticasDeDescargas() { System.out.println("Función aún no implementada."); }
    private void top10LibrosDescargados() { System.out.println("Función aún no implementada."); }
}
