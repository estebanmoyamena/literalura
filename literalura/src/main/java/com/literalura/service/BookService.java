package com.literalura.service;

import com.literalura.dto.AuthorDTO;
import com.literalura.dto.BookDTO;
import com.literalura.dto.LanguageCountDTO;
import com.literalura.model.Book;
import com.literalura.model.Author;
import com.literalura.repository.BookRepository;
import com.literalura.repository.AuthorRepository;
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

    public Book saveBook(BookDTO bookDTO) {
        if (bookDTO == null || bookDTO.authors().isEmpty()) {
            throw new IllegalArgumentException("Datos del libro no válidos");
        }

        AuthorDTO authorDTO = bookDTO.authors().get(0);
        Optional<Author> existingAuthor = authorRepository.findByName(authorDTO.name());

        Author author = existingAuthor.orElseGet(() -> {
            Author newAuthor = new Author(
                    authorDTO.name(),
                    authorDTO.birthYear(),
                    authorDTO.deathYear()
            );
            return authorRepository.save(newAuthor);
        });

        Book book = new Book();
        book.setTitle(bookDTO.title());
        book.setLanguage(bookDTO.languages().get(0));
        book.setDownloadCount(bookDTO.downloadCount());
        book.setAuthor(author);

        return bookRepository.save(book);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Author> getAllAuthors() {
        return authorRepository.findAll();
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

    public BookDTO getBookFromApi(String title) throws Exception {
        return apiService.getBookData(title);
    }
}