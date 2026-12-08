package com.encore.setlist.setlist;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SetlistRepository extends JpaRepository<Setlist, Long> {
    Optional<Setlist> findByConcertId(Long concertId);
    boolean existsByConcertId(Long concertId);

    interface Reference {
        Long getConcertId();
        Long getSetlistId();
    }

    @Query("select s.concert.id as concertId, s.id as setlistId from Setlist s where s.concert.id in :ids")
    List<Reference> findReferences(@Param("ids") Collection<Long> ids);
}
