package com.bookshow.movieservice.controller;

import com.bookshow.movieservice.dto.ShowResponse;
import com.bookshow.movieservice.entity.Movie;
import com.bookshow.movieservice.service.MovieService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    public List<Movie> getMovies(){
        return movieService.getAllMovies();
    }
    @GetMapping("/{id}")
    public Movie getMovie(@PathVariable String id){
        return  movieService.getMovie(id);
    }

    @GetMapping("/{id}/shows")
    public List<ShowResponse> getShows(@PathVariable String id){
        return movieService.getShowsForMovie(id);
    }
    @GetMapping("//show/{showId}")
    public ShowResponse getShow(@PathVariable String showId){
        return movieService.getShow(showId);
    }
    @GetMapping("/search/shows")
    public List<ShowResponse> searchShows(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String genre
    ){
        return movieService.searchShows(city, genre);
    }


}
