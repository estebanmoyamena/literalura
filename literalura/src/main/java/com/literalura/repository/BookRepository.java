package com.literalura.repository;

import com.literalura.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByTitleContainingIgnoreCase(String title);

    @Query("SELECT b.language, COUNT(b) FROM Book b GROUP BY b.language ORDER BY COUNT(b) DESC")
    List<Object[]> countBooksByLanguage();

    List<Book> findTop10ByOrderByDownloadCountDesc();

    List<Book> findByLanguage(String language);

    @Query("SELECT b FROM Book b ORDER BY b.title ASC")
    List<Book> findAllOrderByTitle();
}