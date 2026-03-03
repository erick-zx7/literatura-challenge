# LiterAlura - Catálogo de Libros 📚

¡Bienvenido a **LiterAlura**! Esta aplicación de consola es un sistema de gestión de biblioteca que consume datos reales de la API **Gutendex**. El proyecto demuestra el uso de persistencia de datos relacionales, consumo de API REST y lógica avanzada con Java Streams.

---

## 🛠️ Tecnologías Usadas

![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring](https://img.shields.io/badge/spring-%236DB33F.svg?style=for-the-badge&logo=spring&logoColor=white)
![Postgres](https://img.shields.io/badge/postgres-%23316192.svg?style=for-the-badge&logo=postgresql&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=Hibernate&logoColor=white)
![JSON](https://img.shields.io/badge/json-5E5E5E?style=for-the-badge&logo=json&logoColor=white)

---

## 🚀 Funcionalidades y Manejo de Errores

### 1. Buscar Libro por Título
Consulta la API externa y guarda el libro en la base de datos local.
* **Lógica:** Si el autor no existe en la DB, se crea uno nuevo; si ya existe, se vincula el libro al autor existente.
* **Manejo de Errores:** * Si el libro no se encuentra en la API, se muestra un aviso: `[!] Libro no encontrado`.
    * Si el libro ya está en la base de datos, se evita la duplicidad informando al usuario.
  <img width="431" height="472" alt="imagen" src="https://github.com/user-attachments/assets/a764355c-39c1-4c28-8ae6-9c8fa8b0bdd3" />

### 2. Listar Libros Registrados
Recupera todos los libros almacenados en PostgreSQL y los ordena alfabeticamente en base al título.
* **Manejo de Errores:** Si la base de datos está vacía, el sistema informa que no hay registros disponibles en lugar de mostrar una lista vacía.

  <img width="351" height="372" alt="imagen" src="https://github.com/user-attachments/assets/389608ec-cf2d-4b95-995c-0a784ab32385" />

### 3. Listar Autores Registrados
Muestra los autores almacenados y la lista de sus libros asociados.
* **Manejo de Errores:** Utiliza `FetchType.EAGER` para evitar errores de carga perezosa (`LazyInitializationException`) al mostrar los libros de cada autor.

  <img width="361" height="342" alt="imagen" src="https://github.com/user-attachments/assets/c1695824-22f0-493e-ae62-af0d57cbb34c" />

### 4. Autores Vivos en un Año Específico
Filtra autores que estaban vivos en un año determinado mediante una consulta **JPQL** personalizada.
* **Manejo de Errores:** * Si el usuario ingresa texto en lugar de números, se captura la `NumberFormatException`.
    * Si ningún autor cumple el criterio, se notifica que no hay resultados para ese año.

  <img width="419" height="51" alt="imagen" src="https://github.com/user-attachments/assets/377326c9-6a9a-4f6e-96a6-8f2f1d003845" />

  <img width="341" height="144" alt="imagen" src="https://github.com/user-attachments/assets/c6f6b7fb-4367-4f5c-a7ef-2acd66d0eef7" />


### 5. Listar Libros por Idioma
Filtra los libros por código (es, en, fr, pt).
* **Manejo de Errores:** Si se ingresa un código de idioma que no existe en el catálogo, se informa al usuario para que intente con otro.

<img width="405" height="198" alt="imagen" src="https://github.com/user-attachments/assets/09845328-cb31-458b-be3f-1eb4720b4332" />

<img width="353" height="238" alt="imagen" src="https://github.com/user-attachments/assets/cfb48d60-b197-4a73-8b68-af0b0252522f" />

### 6. Estadísticas de Descargas
Calcula automáticamente el promedio, máximo, mínimo y total de descargas de todo el catálogo.
* **Lógica:** Utiliza la clase `DoubleSummaryStatistics` para un procesamiento eficiente en una sola pasada.
* **Manejo de Errores:** Se valida que existan datos antes de procesar para evitar divisiones por cero o resultados nulos.

<img width="402" height="183" alt="imagen" src="https://github.com/user-attachments/assets/37dad3ff-7183-4d70-b34f-66dcf5822971" />

### 7. Top 10 Libros más Descargados
Muestra el ranking de los libros con mayor número de descargas registrados localmente.
* **Lógica:** Implementado directamente en el repositorio con `findTop10ByOrderBy...` para optimizar el rendimiento de la consulta SQL.

<img width="520" height="345" alt="imagen" src="https://github.com/user-attachments/assets/21762cef-399b-4101-8324-31676ca31be8" />

---

## 🌟 Buenas Prácticas Aplicadas

1.  **Inmutabilidad:** Uso de `Records` para recibir datos de la API.
2.  **Relaciones JPA:** Implementación correcta de `@ManyToOne` y `@OneToMany`.
3.  **Abstracción:** Separación de la lógica de consumo de API (`ConsumoAPI`) y la conversión de datos (`ConvierteDatos`).
4.  **Limpieza de Datos:** Limpieza de nombres de autores y normalización de títulos antes de la persistencia.

---

## ⚙️ Configuración del Proyecto

1. Clonar el repositorio.
2. Crear una base de datos en PostgreSQL
3. Configurar el archivo `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tu_db
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
spring.jpa.hibernate.ddl-auto=update
