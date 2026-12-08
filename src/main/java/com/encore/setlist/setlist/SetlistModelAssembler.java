package com.encore.setlist.setlist;

import com.encore.setlist.concert.ConcertController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class SetlistModelAssembler implements RepresentationModelAssembler<SetlistView, EntityModel<SetlistView>> {
    @Override
    public EntityModel<SetlistView> toModel(SetlistView setlist) {
        var model = EntityModel.of(setlist,
                linkTo(methodOn(SetlistController.class).get(setlist.id())).withSelfRel(),
                linkTo(methodOn(ConcertController.class).get(setlist.concertId())).withRel("concert"));

        // The available actions depend on the current state of the resource.
        if ("DRAFT".equals(setlist.status())) {
            model.add(linkTo(methodOn(SetlistController.class).replaceSongs(setlist.id(), null)).withRel("edit-songs"));
            if (!setlist.songs().isEmpty()) {
                model.add(linkTo(methodOn(SetlistController.class).publish(setlist.id())).withRel("publish"));
            }
        }
        return model;
    }
}
