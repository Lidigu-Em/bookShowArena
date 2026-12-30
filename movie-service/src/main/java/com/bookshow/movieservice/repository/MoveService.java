package com.bookshow.movieservice.repository;

import com.bookshow.movieservice.dto.ShowResponse;
import com.bookshow.movieservice.entity.Movie;

import java.util.List;

public interface MoveService {
    List<Movie> getAllMovies();

    Movie getMovie(String id);

    List<ShowResponse> getShowsForMovie(String movieId);

    ShowResponse getShow(String showId);

    List<ShowResponse> searchShows(String city, String genre);
}
