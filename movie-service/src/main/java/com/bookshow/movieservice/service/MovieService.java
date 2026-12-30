package com.bookshow.movieservice.service;

import com.bookshow.movieservice.dto.ShowResponse;
import com.bookshow.movieservice.entity.Movie;
import com.bookshow.movieservice.exception.ApiException;
import com.bookshow.movieservice.mapper.ShowMapper;
import com.bookshow.movieservice.repository.MoveService;
import com.bookshow.movieservice.repository.MovieRepository;
import com.bookshow.movieservice.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class MovieService implements MoveService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final ShowMapper showMapper;

    @Override
    @Cacheable(value = "movies", unless = "#result == null")
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    @Override
    @Cacheable(value = "movie", key = "#id")
    public Movie getMovie(String id) {

        return movieRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Movie not found:" +id));
    }
    @Override
    @Cacheable(value = "movieShows", key = "#movieId")
    public List<ShowResponse> getShowsForMovie(String movieId) {
        getMovie(movieId);
        return showRepository.findByMovieIdOrderByShowTimeAsc(movieId)
                .stream()
                .map(showMapper::toResponse)
                .toList();
    }
    @Override
    @Cacheable(value = "shows", key = "#showId")
    public ShowResponse getShow(String showId) {
        var show = showRepository.findById(showId)
                .orElseThrow(() ->
                        new ApiException(
                                HttpStatus.NOT_FOUND,
                                "Show not found: " + showId
                        ));

        return showMapper.toResponse(show);
    }
    @Override
    public List<ShowResponse> searchShows(String city, String genre) {

        city = (city == null || city.isBlank()) ? null : city.trim();
        genre = (genre == null || genre.isBlank()) ? null : genre.trim();

        return showRepository.searchShows(city, genre)
                .stream()
                .map(showMapper::toResponse)
                .toList();
    }
}
