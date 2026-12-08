package com.encore.setlist.artist;

import org.springframework.hateoas.server.core.Relation;

@Relation(itemRelation = "artist", collectionRelation = "artists")
public record ArtistView(Long id, String name, String country) {
    static ArtistView from(Artist artist) {
        return new ArtistView(artist.getId(), artist.getName(), artist.getCountry());
    }
}
