package com.encore.setlist.concert;

import com.encore.setlist.artist.ArtistController;
import com.encore.setlist.setlist.SetlistController;
import com.encore.setlist.setlist.SetlistModelAssembler;
import com.encore.setlist.setlist.SetlistService;
import com.encore.setlist.setlist.SetlistView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/concerts")
public class ConcertController {
    private final ConcertService service;
    private final SetlistService setlists;
    private final SetlistModelAssembler setlistModels;

    public ConcertController(ConcertService service, SetlistService setlists,
                             SetlistModelAssembler setlistModels) {
        this.service = service;
        this.setlists = setlists;
        this.setlistModels = setlistModels;
    }

    @GetMapping
    public CollectionModel<EntityModel<ConcertView>> all(@RequestParam(required = false) Long artistId) {
        var self = artistId == null ? linkTo(ConcertController.class).withSelfRel()
                : linkTo(methodOn(ConcertController.class).all(artistId)).withSelfRel();
        return CollectionModel.of(service.all(artistId).stream().map(this::model).toList(), self)
                .withFallbackType(EntityModel.class, ConcertView.class);
    }

    @GetMapping("/{id}")
    public EntityModel<ConcertView> get(@PathVariable long id) {
        return model(service.get(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<ConcertView>> create(@Valid @RequestBody CreateConcert request) {
        var result = model(service.create(request.artistId(), request.venue(), request.city(), request.concertDate()));
        return ResponseEntity.created(result.getRequiredLink("self").toUri()).body(result);
    }

    @PostMapping("/{id}/setlist")
    public ResponseEntity<EntityModel<SetlistView>> createSetlist(@PathVariable long id) {
        var result = setlistModels.toModel(setlists.create(id));
        return ResponseEntity.created(result.getRequiredLink("self").toUri()).body(result);
    }

    private EntityModel<ConcertView> model(ConcertView concert) {
        var result = EntityModel.of(concert,
                linkTo(methodOn(ConcertController.class).get(concert.id())).withSelfRel(),
                linkTo(ConcertController.class).withRel("concerts"),
                linkTo(methodOn(ArtistController.class).get(concert.artistId())).withRel("artist"));
        if (concert.setlistId() == null) {
            result.add(linkTo(methodOn(ConcertController.class).createSetlist(concert.id())).withRel("create-setlist"));
        } else {
            result.add(linkTo(methodOn(SetlistController.class).get(concert.setlistId())).withRel("setlist"));
        }
        return result;
    }

    public record CreateConcert(@NotNull @Positive Long artistId,
                                @NotBlank @Size(max = 150) String venue,
                                @NotBlank @Size(max = 100) String city,
                                @NotNull LocalDate concertDate) {}
}
