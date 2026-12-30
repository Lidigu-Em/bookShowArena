package com.bookshow.movieservice.repository;

import com.bookshow.movieservice.entity.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TheatreRepository extends JpaRepository<Theatre, String> {
}
