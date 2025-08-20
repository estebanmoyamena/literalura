package com.literalura.repository;

import com.literalura.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByName(String name);

    @Query("SELECT a FROM Author a WHERE (:year BETWEEN a.birthYear AND a.deathYear) OR " +
            "(a.birthYear <= :year AND a.deathYear IS NULL)")
    List<Author> findLivingAuthorsByYear(@Param("year") int year);

    List<Author> findAllByOrderByNameAsc();
}