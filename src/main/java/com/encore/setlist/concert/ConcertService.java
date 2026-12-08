package com.encore.setlist.concert;

import com.encore.setlist.artist.ArtistService;
import com.encore.setlist.common.ApiException;
import com.encore.setlist.setlist.SetlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ConcertService {
    private final ConcertRepository concerts;
    private final ArtistService artists;
    private final SetlistRepository setlists;

    public ConcertService(ConcertRepository concerts, ArtistService artists, SetlistRepository setlists) {
        this.concerts = concerts;
        this.artists = artists;
        this.setlists = setlists;
    }

    public List<ConcertView> all(Long artistId) {
        if (artistId != null) artists.require(artistId);
        var result = artistId == null ? concerts.findAllByOrderByConcertDateDescIdDesc()
                : concerts.findByArtistIdOrderByConcertDateDescIdDesc(artistId);
        if (result.isEmpty()) return List.of();

        // Fetch the related IDs in one query instead of querying for each concert.
        Map<Long, Long> setlistIds = new HashMap<>();
        setlists.findReferences(result.stream().map(Concert::getId).toList())
                .forEach(ref -> setlistIds.put(ref.getConcertId(), ref.getSetlistId()));
        return result.stream().map(c -> ConcertView.from(c, setlistIds.get(c.getId()))).toList();
    }

    public ConcertView get(long id) {
        return ConcertView.from(require(id), setlists.findByConcertId(id)
                .map(s -> s.getId()).orElse(null));
    }

    @Transactional
    public ConcertView create(long artistId, String venue, String city, LocalDate date) {
        var concert = new Concert(artists.require(artistId), venue, city, date);
        return ConcertView.from(concerts.save(concert), null);
    }

    public Concert require(long id) {
        return concerts.findById(id).orElseThrow(() -> ApiException.notFound("Concert", id));
    }
}
