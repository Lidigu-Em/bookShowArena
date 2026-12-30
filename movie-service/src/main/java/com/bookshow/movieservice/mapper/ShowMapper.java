package com.bookshow.movieservice.mapper;

import com.bookshow.movieservice.dto.ShowResponse;
import com.bookshow.movieservice.entity.Show;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ShowMapper {

    public ShowResponse toResponse(Show show) {

        return new ShowResponse(
                show.getId(),
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getMovie().getGenre(),
                show.getTheatre().getName(),
                show.getTheatre().getCity(),
                show.getTheatre().getLocality(),
                show.getTheatre().getAddress(),
                Objects.toString(show.getShowTime(), null),
                Objects.toString(show.getPrice(), null)
        );
    }
}
