package com.literalura.service;

import com.literalura.dto.LanguageCountDTO;
import com.literalura.model.Author;
import com.literalura.model.Book;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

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
        displayWelcome();
        boolean running = true;

        while (running) {
            displayMenu();
            int option = getOption();
            running = handleOption(option);
        }

        scanner.close();
        System.out.println("👋 ¡Gracias por usar LiterAlura!");
    }

    private void displayWelcome() {
        System.out.println("=".repeat(50));
        System.out.println("🌟 BIENVENIDO A LITERALURA 🌟");
        System.out.println("Tu catálogo personal de libros");
        System.out.println("=".repeat(50));
    }

    private void displayMenu() {
        System.out.println("\n📚 MENÚ PRINCIPAL:");
        System.out.println("1. 🔍 Buscar libro por título");
        System.out.println("2. 📖 Listar todos los libros");
        System.out.println("3. 👥 Listar todos los autores");
        System.out.println("4. 🎂 Buscar autores vivos por año");
        System.out.println("5. 🌐 Estadísticas por idioma");
        System.out.println("6. 🏆 Top 10 libros más descargados");
        System.out.println("7. 🈯 Buscar libros por idioma");
        System.out.println("0. ❌ Salir");
        System.out.print("Seleccione una opción: ");
    }

    private int getOption() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private boolean handleOption(int option) {
        switch (option) {
            case 1 -> searchBook();
            case 2 -> listBooks();
            case 3 -> listAuthors();
            case 4 -> searchLivingAuthors();
            case 5 -> showLanguageStats();
            case 6 -> showTopDownloads();
            case 7 -> searchByLanguage();
            case 0 -> {
                return false;
            }
            default -> System.out.println("❌ Opción no válida. Intente nuevamente.");
        }

        System.out.println("\n⏎ Presione Enter para continuar...");
        scanner.nextLine();
        return true;
    }

    private void searchBook() {
        System.out.println("\n🔍 BÚSQUEDA DE LIBRO");
        System.out.print("📝 Ingrese el título del libro: ");
        String title = scanner.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("❌ El título no puede estar vacío.");
            return;
        }

        try {
            System.out.println("⏳ Buscando en la API...");
            Book book = bookService.searchAndSaveBook(title);

            System.out.println("\n✅ LIBRO ENCONTRADO Y GUARDADO:");
            System.out.println("─".repeat(40));
            System.out.println("📖 Título: " + book.getTitle());
            System.out.println("👤 Autor: " + (book.getAuthor() != null ? book.getAuthor().getName() : "Desconocido"));
            System.out.println("🌐 Idioma: " + book.getLanguage());
            System.out.println("⬇️ Descargas: " + book.getDownloadCount());
            System.out.println("─".repeat(40));

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            System.out.println("💡 Intente con otro título o verifique su conexión.");
        }
    }

    private void listBooks() {
        System.out.println("\n📖 LISTADO DE LIBROS");
        List<Book> books = bookService.getAllBooks();

        if (books.isEmpty()) {
            System.out.println("📭 No hay libros registrados en el catálogo.");
            System.out.println("💡 Use la opción 1 para buscar y agregar libros.");
            return;
        }

        System.out.println("📚 Total de libros: " + books.size());
        System.out.println("=".repeat(60));

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            System.out.println((i + 1) + ". " + book.getTitle());
            System.out.println("   👤 Autor: " + (book.getAuthor() != null ? book.getAuthor().getName() : "Desconocido"));
            System.out.println("   🌐 Idioma: " + book.getLanguage());
            System.out.println("   ⬇️ Descargas: " + book.getDownloadCount());
            System.out.println("-".repeat(40));
        }
    }

    private void listAuthors() {
        System.out.println("\n👥 LISTADO DE AUTORES");
        List<Author> authors = bookService.getAllAuthors();

        if (authors.isEmpty()) {
            System.out.println("📭 No hay autores registrados en el catálogo.");
            return;
        }

        System.out.println("🎭 Total de autores: " + authors.size());
        System.out.println("=".repeat(50));

        for (int i = 0; i < authors.size(); i++) {
            Author author = authors.get(i);
            System.out.println((i + 1) + ". " + author.getName());
            System.out.println("   🎂 Años: " + author.getBirthYear() + " - " +
                    (author.getDeathYear() != null ? author.getDeathYear() : "Presente"));
            System.out.println("   📚 Libros: " + author.getBooks().size());
            System.out.println("-".repeat(30));
        }
    }

    private void searchLivingAuthors() {
        System.out.println("\n🎂 AUTORES VIVOS EN UN AÑO");
        System.out.print("📅 Ingrese el año a consultar: ");

        try {
            int year = Integer.parseInt(scanner.nextLine());

            if (year < 1000 || year > 2100) {
                System.out.println("❌ Por favor ingrese un año válido (1000-2100).");
                return;
            }

            List<Author> authors = bookService.getLivingAuthorsByYear(year);

            if (authors.isEmpty()) {
                System.out.println("📭 No se encontraron autores vivos en el año " + year);
                return;
            }

            System.out.println("\n👥 AUTORES VIVOS EN " + year + ":");
            System.out.println("=".repeat(50));

            for (int i = 0; i < authors.size(); i++) {
                Author author = authors.get(i);
                System.out.println((i + 1) + ". " + author.getName());
                System.out.println("   🎂 Nacimiento: " + author.getBirthYear());
                System.out.println("   ⚰️  Fallecimiento: " +
                        (author.getDeathYear() != null ? author.getDeathYear() : "Presente"));
                System.out.println("   📚 Libros: " + author.getBooks().size());
                System.out.println("-".repeat(30));
            }

        } catch (NumberFormatException e) {
            System.out.println("❌ Por favor ingrese un año válido (número).");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private void showLanguageStats() {
        System.out.println("\n🌐 ESTADÍSTICAS POR IDIOMA");
        List<LanguageCountDTO> stats = bookService.getBooksByLanguage();

        if (stats.isEmpty()) {
            System.out.println("📭 No hay estadísticas disponibles.");
            System.out.println("💡 Agregue algunos libros primero.");
            return;
        }

        System.out.println("📊 DISTRIBUCIÓN POR IDIOMA:");
        System.out.println("=".repeat(30));

        long totalBooks = stats.stream().mapToLong(LanguageCountDTO::count).sum();

        for (LanguageCountDTO stat : stats) {
            double percentage = (stat.count() * 100.0) / totalBooks;
            System.out.printf("🗣️ %s: %d libros (%.1f%%)\n",
                    stat.language(), stat.count(), percentage);
        }

        System.out.println("─".repeat(30));
        System.out.printf("📚 Total: %d libros\n", totalBooks);
    }

    private void showTopDownloads() {
        System.out.println("\n🏆 TOP 10 LIBROS MÁS DESCARGADOS");
        List<Book> topBooks = bookService.getTop10DownloadedBooks();

        if (topBooks.isEmpty()) {
            System.out.println("📭 No hay libros registrados.");
            return;
        }

        System.out.println("⬇️ LIBROS MÁS POPULARES:");
        System.out.println("=".repeat(70));

        for (int i = 0; i < topBooks.size(); i++) {
            Book book = topBooks.get(i);
            System.out.printf("%2d. 📖 %-40s ⬇️ %,12.0f\n",
                    (i + 1),
                    truncate(book.getTitle(), 40),
                    book.getDownloadCount());
            System.out.printf("    👤 %s\n",
                    (book.getAuthor() != null ? book.getAuthor().getName() : "Desconocido"));
            System.out.printf("    🌐 %s\n", book.getLanguage());
            System.out.println("-".repeat(50));
        }
    }

    private void searchByLanguage() {
        System.out.println("\n🈯 BUSCAR LIBROS POR IDIOMA");
        System.out.println("💡 Idiomas comunes: es (Español), en (Inglés), fr (Francés), pt (Portugués)");
        System.out.print("🌐 Ingrese el código del idioma (ej: es, en, fr): ");

        String language = scanner.nextLine().trim().toLowerCase();

        if (language.isEmpty()) {
            System.out.println("❌ El idioma no puede estar vacío.");
            return;
        }

        if (language.length() != 2) {
            System.out.println("❌ Por favor ingrese un código de idioma de 2 letras.");
            return;
        }

        List<Book> books = bookService.getBooksByLanguage(language);

        if (books.isEmpty()) {
            System.out.println("📭 No se encontraron libros en el idioma '" + language + "'");
            return;
        }

        System.out.println("\n📚 LIBROS EN " + language.toUpperCase() + ":");
        System.out.println("=".repeat(60));

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            System.out.println((i + 1) + ". " + book.getTitle());
            System.out.println("   👤 Autor: " + (book.getAuthor() != null ? book.getAuthor().getName() : "Desconocido"));
            System.out.println("   ⬇️ Descargas: " + book.getDownloadCount());
            System.out.println("-".repeat(40));
        }

        System.out.println("📊 Total: " + books.size() + " libros");
    }

    private String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}