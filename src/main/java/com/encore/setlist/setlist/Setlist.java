package com.encore.setlist.setlist;

import com.encore.setlist.concert.Concert;
import com.encore.setlist.common.ApiException;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "setlists")
public class Setlist {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "concert_id", nullable = false, unique = true)
    private Concert concert;
    @Column(nullable = false)
    private boolean published;
    @Version
    private long version;

    @ElementCollection
    @CollectionTable(name = "setlist_songs", joinColumns = @JoinColumn(name = "setlist_id"))
    @OrderColumn(name = "song_position")
    @Column(name = "song_title", nullable = false, length = 150)
    private List<String> songs = new ArrayList<>();

    protected Setlist() {}

    public Setlist(Concert concert) { this.concert = concert; }

    public void replaceSongs(List<String> titles) {
        requireDraft();
        songs.clear();
        titles.stream().map(String::strip).forEach(songs::add);
    }

    public void publish() {
        requireDraft();
        if (songs.isEmpty()) throw ApiException.conflict("Add at least one song before publishing.");
        published = true;
    }

    private void requireDraft() {
        if (published) throw ApiException.conflict("A published setlist cannot be edited or published again.");
    }

    public Long getId() { return id; }
    public Concert getConcert() { return concert; }
    public boolean isPublished() { return published; }
    public List<String> getSongs() { return List.copyOf(songs); }
}
