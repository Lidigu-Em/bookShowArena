package com.bookshow.movieservice.repository;

import com.bookshow.movieservice.entity.Show;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ShowRepository extends JpaRepository<Show, String> {

    /**
     * apply filters to the database instead of loading every show
     * @param city
     * @param genre
     * @return
     */
    @Query("""
            SELECT s FROM Show s
            JOIN s.movie m
            JOIN s.theatre t
            WHERE (:city IS NULL OR LOWER(t.city) = LOWER(:city))
            AND (:genre IS NULL OR LOWER(m.genre) = LOWER(:genre))
            ORDER BY s.showTime
            """)
    List<Show> searchShows(
            @Param("city") String city,
            @Param("genre") String genre
    );
    List<Show> findByMovieIdOrderByShowTimeAsc(String movieId);
}
