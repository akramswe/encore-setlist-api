package com.encore.setlist.common;

import com.encore.setlist.artist.ArtistController;
import com.encore.setlist.concert.ConcertController;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
public class ApiController {
    @GetMapping("/api")
    public RepresentationModel<?> home() {
        return new RepresentationModel<>()
                .add(linkTo(methodOn(ApiController.class).home()).withSelfRel())
                .add(linkTo(ArtistController.class).withRel("artists"))
                .add(linkTo(ConcertController.class).withRel("concerts"));
    }
}
