package com.alura.literatura.principal;

import com.alura.literatura.model.*;
import com.alura.literatura.repository.AutorRepository;
import com.alura.literatura.repository.LibroRepository;
import com.alura.literatura.service.ConsumoAPI;
import com.alura.literatura.service.ConvierteDatos;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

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

    private void buscarLibroWeb() {
        DatosLibro datos = getDatosLibro();

        if (datos == null) {
            System.out.println("\n[!]No se encontraron resultados para la búsqueda. Intenta con otro titulo");
            return;
        }

        if (datos != null) {
            Optional<Libro> libroExistente = libroRepository.findByTituloContainsIgnoreCase(datos.titulo());
            if (libroExistente.isPresent()) {
                System.out.println("\nEl libro ya esta registrado en tu catalogo.");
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
            System.out.println("\nLibro registrado exitosamente.");
        }
    }

    private DatosLibro getDatosLibro() {
        System.out.println("Ingrese el nombre del libro que desea buscar:");
        var nombreLibro = lectura.nextLine();
        var json = consumoApi.obtenerDatos(URL_BASE + "?search=" + nombreLibro.replace(" ", "%20"));
        var datosBusqueda = conversor.obtenerDatos(json, DatosRespuestaAPI.class);

        if (datosBusqueda.resultadoLibros() == null || datosBusqueda.resultadoLibros().isEmpty()) {
            return null;
        }

        return datosBusqueda.resultadoLibros().stream()
                .filter(l -> l.titulo().toUpperCase().contains(nombreLibro.toUpperCase()))
                .findFirst()
                .orElse(null);
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();

        if (libros.isEmpty()) {
            System.out.println("\\n[!] No hay libros registrados en el catálogo.");
        } else {
            System.out.println("\n--- LIBROS REGISTRADOS EN TU CATÁLOGO ---");
            libros.stream()
                    .sorted(Comparator.comparing(Libro::getTitulo))
                    .forEach(System.out::println);
            System.out.println("----------------------------------------\n");
        }
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();

        if (autores.isEmpty()) {
            System.out.println("\\n[!] No hay autores registrados en el catálogo.");
        } else {
            System.out.println("\n--- AUTORES REGISTRADOS EN TU CATÁLOGO ---");
            autores.forEach(a -> {
                String librosAsociados = a.getLibros().stream()
                        .map(Libro::getTitulo)
                        .collect(Collectors.joining(", "));
                System.out.printf(
                        "Autor: %s\nFecha de Nacimiento: %s\nFecha de Fallecimiento: %s\nLibros: [%s]\n",
                        a.getNombre(),
                        a.getFechaDeNacimiento() != null ? a.getFechaDeNacimiento().toString() : "Desconocido",
                        a.getFechaDeFallecimiento() != null ? a.getFechaDeFallecimiento().toString() : "Desconocido",
                        librosAsociados);
                System.out.println("----------------------------------------\n");
            });
        }
    }

    private void listarAutoresVivosPorAño() {
        System.out.println("Ingresa el año vivo de autor(es) que deseas buscar");
        try {
            var year = Integer.parseInt(lectura.nextLine());
            List<Autor> autoresVivos = autorRepository.buscarAutoresVivosPorAnio(year);

            if (autoresVivos.isEmpty()) {
                System.out.println("\n[!] No se encontraron autores vivos en el año " + year);
            } else {
                System.out.println("\n--- AUTORES VIVOS EN EL AÑO " + year + " ---");
                autoresVivos.forEach(a -> {
                            System.out.printf("Autor: %s\nFecha de Nacimiento: %s\nFecha de Fallecimiento: %s\n",
                                    a.getNombre(),
                                    a.getFechaDeNacimiento(),
                                    (a.getFechaDeFallecimiento() != null ? a.getFechaDeFallecimiento() : "Presente"));
                        });
                    System.out.println("----------------------------------------\n");
            }
        } catch (NumberFormatException e) {
            System.out.println("[!] Por favor, ingresa un número de año válido.");
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("""
            Ingrese el idioma para buscar los libros:
            es - español
            en - inglés
            fr - francés
            pt - portugués
            """);
        var idioma = lectura.nextLine();
        List<Libro> librosPorIdioma = libroRepository.findByIdioma(idioma);

        if (librosPorIdioma.isEmpty()) {
            System.out.println("\n[!] No se encontraron libros en el idioma " + idioma);
        } else {
            System.out.println("\n--- LIBROS EN EL IDIOMA " + idioma.toUpperCase() + " ---");
            librosPorIdioma.forEach(System.out::println);
            System.out.println("----------------------------------------\n");
        }
    }

    private void generarEstadisticasDeDescargas() {
        List<Libro> libros = libroRepository.findAll();

        if (libros.isEmpty()) {
            System.out.println("\n[!] No hay libros registrados en el catálogo.");
            return;
        }

        DoubleSummaryStatistics est = libros.stream()
                .filter(l -> l.getNumeroDeDescargas() > 0)
                .collect(Collectors.summarizingDouble(Libro::getNumeroDeDescargas));

        System.out.println("\n--------- ESTADÍSTICAS DEL CATÁLOGO ---------");
        System.out.printf(" Cantidad de libros: %d\n", est.getCount());
        System.out.printf(" Promedio de descargas: %.2f\n", est.getAverage());
        System.out.printf(" Máximo de descargas: %.0f\n", est.getMax());
        System.out.printf(" Mínimo de descargas: %.0f\n", est.getMin());
        System.out.println("---------------------------------------------\n");    }

    private void top10LibrosDescargados() {
        List<Libro> topLibros = libroRepository.findTop10ByOrderByNumeroDeDescargasDesc();

        if (topLibros.isEmpty()) {
            System.out.println("\n[!] No hay libros registrados en el catálogo para mostrar el top 10.");
        } else {
            System.out.println("\n--- TOP 10 LIBROS MÁS DESCARGADOS ---");
            for (int i = 0; i < topLibros.size(); i++) {
                Libro l = topLibros.get(i);
                System.out.printf("%d. %s [Descargas: %.0f]\n",
                        (i + 1), l.getTitulo(), l.getNumeroDeDescargas());
            }
            System.out.println("----------------------------------------\n");
        }
    }
}
