package com.encore.setlist.setlist;

import com.encore.setlist.common.ApiException;
import com.encore.setlist.concert.ConcertService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SetlistService {
    private final SetlistRepository repository;
    private final ConcertService concerts;
    private final ApplicationEventPublisher events;

    public SetlistService(SetlistRepository repository, ConcertService concerts, ApplicationEventPublisher events) {
        this.repository = repository;
        this.concerts = concerts;
        this.events = events;
    }

    public SetlistView get(long id) { return SetlistView.from(require(id)); }

    @Transactional
    public SetlistView create(long concertId) {
        var concert = concerts.require(concertId);
        if (repository.existsByConcertId(concertId)) {
            throw ApiException.conflict("This concert already has a setlist.");
        }
        return SetlistView.from(repository.saveAndFlush(new Setlist(concert)));
    }

    @Transactional
    public SetlistView replaceSongs(long id, List<String> songs) {
        var setlist = require(id);
        setlist.replaceSongs(songs);
        return SetlistView.from(setlist);
    }

    @Transactional
    public SetlistView publish(long id) {
        var setlist = require(id);
        setlist.publish();
        var result = SetlistView.from(setlist);
        events.publishEvent(new SetlistPublished(id, result.concertId(), result.songs().size()));
        return result;
    }

    private Setlist require(long id) {
        return repository.findById(id).orElseThrow(() -> ApiException.notFound("Setlist", id));
    }
}
