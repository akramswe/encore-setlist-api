package com.encore.setlist.concert;

import com.encore.setlist.artist.Artist;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "concerts")
public class Concert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;
    @Column(nullable = false, length = 150)
    private String venue;
    @Column(nullable = false, length = 100)
    private String city;
    @Column(name = "concert_date", nullable = false)
    private LocalDate concertDate;

    protected Concert() {}

    public Concert(Artist artist, String venue, String city, LocalDate concertDate) {
        this.artist = artist;
        this.venue = venue.strip();
        this.city = city.strip();
        this.concertDate = concertDate;
    }

    public Long getId() { return id; }
    public Artist getArtist() { return artist; }
    public String getVenue() { return venue; }
    public String getCity() { return city; }
    public LocalDate getConcertDate() { return concertDate; }
}
