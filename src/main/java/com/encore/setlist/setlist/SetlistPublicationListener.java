package com.encore.setlist.setlist;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class SetlistPublicationListener {
    private static final Logger log = LoggerFactory.getLogger(SetlistPublicationListener.class);

    // A rolled-back publication must not produce a notification.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPublished(SetlistPublished event) {
        log.info("Setlist {} published for concert {} ({} songs)",
                event.setlistId(), event.concertId(), event.songCount());
    }
}
