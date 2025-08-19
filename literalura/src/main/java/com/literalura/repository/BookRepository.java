package com.literalura.repository;

import com.literalura.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    @Query("SELECT b.language, COUNT(b) FROM Book b GROUP BY b.language")
    List<Object[]> countBooksByLanguage();

    List<Book> findTop10ByOrderByDownloadCountDesc();
}