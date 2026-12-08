package com.encore.setlist.concert;

import org.springframework.hateoas.server.core.Relation;
import java.time.LocalDate;

@Relation(itemRelation = "concert", collectionRelation = "concerts")
public record ConcertView(Long id, Long artistId, String artistName, String venue,
                          String city, LocalDate concertDate, Long setlistId) {
    static ConcertView from(Concert concert, Long setlistId) {
        return new ConcertView(concert.getId(), concert.getArtist().getId(),
                concert.getArtist().getName(), concert.getVenue(), concert.getCity(),
                concert.getConcertDate(), setlistId);
    }
}
