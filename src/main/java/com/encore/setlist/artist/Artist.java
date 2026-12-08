package com.encore.setlist.artist;

import jakarta.persistence.*;

@Entity
@Table(name = "artists")
public class Artist {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 100)
    private String country;

    protected Artist() {}

    public Artist(String name, String country) {
        this.name = name.strip();
        this.country = country.strip();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCountry() { return country; }
}
