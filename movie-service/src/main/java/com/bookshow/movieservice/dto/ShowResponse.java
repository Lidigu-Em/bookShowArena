package com.bookshow.movieservice.dto;

import java.io.Serializable;

public record ShowResponse (
        String showId,
        String movieId,
        String movieTitle,
        String genre,
        String theatreName,
        String theatreCity,
        String theatreLocality,
        String theatreAddress,
        String showTime,
        String price
) implements Serializable {
}
