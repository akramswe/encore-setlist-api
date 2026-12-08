package com.encore.setlist.setlist;

import org.springframework.hateoas.server.core.Relation;
import java.util.List;

@Relation(itemRelation = "setlist", collectionRelation = "setlists")
public record SetlistView(Long id, Long concertId, String status, List<String> songs) {
    static SetlistView from(Setlist setlist) {
        return new SetlistView(setlist.getId(), setlist.getConcert().getId(),
                setlist.isPublished() ? "PUBLISHED" : "DRAFT", setlist.getSongs());
    }
}
