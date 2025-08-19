package com.literalura.service;

import com.literalura.dto.BookDTO;
import com.literalura.dto.LanguageCountDTO;
import com.literalura.model.Author;
import com.literalura.model.Book;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import java.util.Scanner;
import java.util.InputMismatchException;
import java.util.List;

@Service
public class MenuService implements CommandLineRunner {
    private final Scanner scanner;
    private final BookService bookService;

    public MenuService(BookService bookService) {
        this.scanner = new Scanner(System.in);
        this.bookService = bookService;
    }

    @Override
    public void run(String... args) {
        boolean running = true;
        while (running) {
            printMenu();
            try {
                int option = scanner.nextInt();
                scanner.nextLine(); // Limpiar buffer

                switch (option) {
                    case 1 -> searchBookByTitle();
                    case 2 -> listAllBooks();
                    case 3 -> listAllAuthors();
                    case 4 -> listLivingAuthorsByYear();
                    case 5 -> showLanguageStatistics();
                    case 6 -> showTop10DownloadedBooks();
                    case 0 -> running = false;
                    default -> System.out.println("Opción no válida");
                }
            } catch (InputMismatchException e) {
                System.out.println("Por favor ingrese un número válido");
                scanner.nextLine(); // Limpiar buffer
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Saliendo de LiterAlura...");
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n=== LiterAlura ===");
        System.out.println("1. Buscar libro por título");
        System.out.println("2. Listar libros registrados");
        System.out.println("3. Listar autores registrados");
        System.out.println("4. Buscar autores vivos por año");
        System.out.println("5. Estadísticas por idioma");
        System.out.println("6. Top 10 libros más descargados");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private void searchBookByTitle() {
        System.out.print("Ingrese título del libro: ");
        String title = scanner.nextLine();

        try {
            BookDTO bookDTO = bookService.getBookFromApi(title);
            if (bookDTO == null) {
                System.out.println("Libro no encontrado");
                return;
            }

            Book savedBook = bookService.saveBook(bookDTO);
            System.out.println("Libro guardado exitosamente:\n" + savedBook);
        } catch (Exception e) {
            System.out.println("Error al buscar libro: " + e.getMessage());
        }
    }

    private void listAllBooks() {
        List<Book> books = bookService.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No hay libros registrados");
            return;
        }
        System.out.println("\n=== Libros Registrados ===");
        books.forEach(System.out::println);
    }

    private void listAllAuthors() {
        List<Author> authors = bookService.getAllAuthors();
        if (authors.isEmpty()) {
            System.out.println("No hay autores registrados");
            return;
        }
        System.out.println("\n=== Autores Registrados ===");
        authors.forEach(System.out::println);
    }

    private void listLivingAuthorsByYear() {
        System.out.print("Ingrese año a consultar: ");
        try {
            int year = scanner.nextInt();
            scanner.nextLine(); // Limpiar buffer

            List<Author> authors = bookService.getLivingAuthorsByYear(year);
            if (authors.isEmpty()) {
                System.out.println("No se encontraron autores vivos en " + year);
                return;
            }
            System.out.println("\n=== Autores vivos en " + year + " ===");
            authors.forEach(System.out::println);
        } catch (InputMismatchException e) {
            System.out.println("Ingrese un año válido");
            scanner.nextLine(); // Limpiar buffer
        }
    }

    private void showLanguageStatistics() {
        List<LanguageCountDTO> stats = bookService.getBooksByLanguage();
        if (stats.isEmpty()) {
            System.out.println("No hay estadísticas disponibles");
            return;
        }
        System.out.println("\n=== Estadísticas por idioma ===");
        stats.forEach(System.out::println);
    }

    private void showTop10DownloadedBooks() {
        List<Book> topBooks = bookService.getTop10DownloadedBooks();
        if (topBooks.isEmpty()) {
            System.out.println("No hay libros registrados");
            return;
        }
        System.out.println("\n=== Top 10 libros más descargados ===");
        for (int i = 0; i < topBooks.size(); i++) {
            Book book = topBooks.get(i);
            System.out.println((i+1) + ". " + book.getTitle() +
                    " - " + book.getDownloadCount() + " descargas");
        }
    }
}