package com.encore.setlist.artist;

import com.encore.setlist.concert.ConcertController;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/artists")
public class ArtistController {
    private final ArtistService service;

    public ArtistController(ArtistService service) { this.service = service; }

    @GetMapping
    public CollectionModel<EntityModel<ArtistView>> all() {
        return CollectionModel.of(service.all().stream().map(this::model).toList(),
                linkTo(methodOn(ArtistController.class).all()).withSelfRel())
                .withFallbackType(EntityModel.class, ArtistView.class);
    }

    @GetMapping("/{id}")
    public EntityModel<ArtistView> get(@PathVariable long id) {
        return model(service.get(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<ArtistView>> create(@Valid @RequestBody CreateArtist request) {
        var result = model(service.create(request.name(), request.country()));
        return ResponseEntity.created(result.getRequiredLink("self").toUri()).body(result);
    }

    private EntityModel<ArtistView> model(ArtistView artist) {
        return EntityModel.of(artist,
                linkTo(methodOn(ArtistController.class).get(artist.id())).withSelfRel(),
                linkTo(methodOn(ArtistController.class).all()).withRel("artists"),
                linkTo(methodOn(ConcertController.class).all(artist.id())).withRel("concerts"));
    }

    public record CreateArtist(@NotBlank @Size(max = 120) String name,
                               @NotBlank @Size(max = 100) String country) {}
}
