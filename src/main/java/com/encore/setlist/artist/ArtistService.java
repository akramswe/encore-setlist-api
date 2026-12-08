package com.encore.setlist.artist;

import com.encore.setlist.common.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ArtistService {
    private final ArtistRepository repository;

    public ArtistService(ArtistRepository repository) { this.repository = repository; }

    public List<ArtistView> all() {
        return repository.findAllByOrderByNameAscIdAsc().stream().map(ArtistView::from).toList();
    }

    public ArtistView get(long id) { return ArtistView.from(require(id)); }

    @Transactional
    public ArtistView create(String name, String country) {
        return ArtistView.from(repository.save(new Artist(name, country)));
    }

    public Artist require(long id) {
        return repository.findById(id).orElseThrow(() -> ApiException.notFound("Artist", id));
    }
}
