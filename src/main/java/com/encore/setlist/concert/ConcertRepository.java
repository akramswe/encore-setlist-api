package com.encore.setlist.concert;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConcertRepository extends JpaRepository<Concert, Long> {
    @EntityGraph(attributePaths = "artist")
    List<Concert> findAllByOrderByConcertDateDescIdDesc();

    @EntityGraph(attributePaths = "artist")
    List<Concert> findByArtistIdOrderByConcertDateDescIdDesc(Long artistId);
}
