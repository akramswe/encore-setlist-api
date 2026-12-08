package com.encore.setlist.setlist;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/setlists")
public class SetlistController {
    private final SetlistService service;
    private final SetlistModelAssembler models;

    public SetlistController(SetlistService service, SetlistModelAssembler models) {
        this.service = service;
        this.models = models;
    }

    @GetMapping("/{id}")
    public EntityModel<SetlistView> get(@PathVariable long id) {
        return models.toModel(service.get(id));
    }

    @PutMapping("/{id}/songs")
    public EntityModel<SetlistView> replaceSongs(@PathVariable long id, @Valid @RequestBody EditSongs request) {
        return models.toModel(service.replaceSongs(id, request.songs()));
    }

    @PostMapping("/{id}/publish")
    public EntityModel<SetlistView> publish(@PathVariable long id) {
        return models.toModel(service.publish(id));
    }

    public record EditSongs(@NotNull @Size(max = 100) List<@NotBlank @Size(max = 150) String> songs) {}
}
