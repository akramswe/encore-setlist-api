package com.encore.setlist.setlist;

import com.encore.setlist.artist.Artist;
import com.encore.setlist.concert.Concert;
import com.encore.setlist.common.ApiException;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

class SetlistTest {
    private Setlist draft() {
        return new Setlist(new Concert(new Artist("Northern Lights", "Austria"),
                "Small Hall", "Vienna", LocalDate.of(2025, 11, 15)));
    }

    @Test
    void keepsSongOrderAndTrimsTitles() {
        var setlist = draft();
        setlist.replaceSongs(List.of(" First Light ", "Last Train", "First Light"));
        assertThat(setlist.getSongs()).containsExactly("First Light", "Last Train", "First Light");
    }

    @Test
    void cannotPublishAnEmptySetlist() {
        var setlist = draft();
        assertThatThrownBy(setlist::publish).isInstanceOf(ApiException.class);
        assertThat(setlist.isPublished()).isFalse();
    }

    @Test
    void publishedSetlistIsReadOnly() {
        var setlist = draft();
        setlist.replaceSongs(List.of("First Light"));
        setlist.publish();
        assertThat(setlist.isPublished()).isTrue();
        assertThatThrownBy(() -> setlist.replaceSongs(List.of("Last Train"))).isInstanceOf(ApiException.class);
        assertThatThrownBy(setlist::publish).isInstanceOf(ApiException.class);
    }
}
