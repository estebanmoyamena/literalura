package com.literalura.service;

import com.literalura.dto.BookDTO;
import com.literalura.dto.LanguageCountDTO;
import com.literalura.model.Author;
import com.literalura.model.Book;
import com.literalura.repository.AuthorRepository;
import com.literalura.repository.BookRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final ApiService apiService;

    public BookService(BookRepository bookRepository,
                       AuthorRepository authorRepository,
                       ApiService apiService) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.apiService = apiService;
    }

    public Book searchAndSaveBook(String title) throws Exception {
        BookDTO bookDTO = apiService.getBookData(title);
        if (bookDTO == null) {
            throw new RuntimeException("Libro no encontrado en la API");
        }
        return saveBook(bookDTO);
    }

    public Book saveBook(BookDTO bookDTO) {
        // Verificar si el libro ya existe
        Optional<Book> existingBook = bookRepository.findByTitleContainingIgnoreCase(bookDTO.title())
                .stream()
                .findFirst();

        if (existingBook.isPresent()) {
            return existingBook.get();
        }

        // Manejar el autor
        Author author = null;
        if (!bookDTO.authors().isEmpty()) {
            var authorDTO = bookDTO.authors().get(0);
            Optional<Author> existingAuthor = authorRepository.findByName(authorDTO.name());

            author = existingAuthor.orElseGet(() -> {
                Author newAuthor = new Author(
                        authorDTO.name(),
                        authorDTO.birthYear(),
                        authorDTO.deathYear()
                );
                return authorRepository.save(newAuthor);
            });
        }

        // Crear y guardar el libro
        Book book = new Book();
        book.setTitle(bookDTO.title());
        book.setLanguage(!bookDTO.languages().isEmpty() ? bookDTO.languages().get(0) : "en");
        book.setDownloadCount(bookDTO.downloadCount());
        book.setAuthor(author);

        return bookRepository.save(book);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAllOrderByTitle();
    }

    public List<Author> getAllAuthors() {
        return authorRepository.findAllByOrderByNameAsc();
    }

    public List<Author> getLivingAuthorsByYear(int year) {
        return authorRepository.findLivingAuthorsByYear(year);
    }

    public List<LanguageCountDTO> getBooksByLanguage() {
        return bookRepository.countBooksByLanguage().stream()
                .map(obj -> new LanguageCountDTO((String) obj[0], (Long) obj[1]))
                .collect(Collectors.toList());
    }

    public List<Book> getTop10DownloadedBooks() {
        return bookRepository.findTop10ByOrderByDownloadCountDesc();
    }

    public List<Book> getBooksByLanguage(String language) {
        return bookRepository.findByLanguage(language);
    }
}