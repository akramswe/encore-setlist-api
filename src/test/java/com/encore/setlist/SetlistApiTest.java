package com.encore.setlist;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import java.net.URI;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class SetlistApiTest {
    private static final String HAL = "application/hal+json";
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void followsLinksFromArtistToPublishedSetlist(CapturedOutput output) throws Exception {
        var root = read(mvc.perform(get("/api").accept(HAL)));
        var artist = createArtist(link(root, "artists"));
        var concert = createConcert(artist.get("id").asLong());

        var artistConcerts = read(mvc.perform(get(link(artist, "concerts")).accept(HAL))
                .andExpect(jsonPath("$._embedded.concerts[0].id").value(concert.get("id").asInt())));
        assertThat(artistConcerts.path("_links").has("self")).isTrue();

        var draft = read(mvc.perform(post(link(concert, "create-setlist")).accept(HAL))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$._links.publish").doesNotExist()));

        mvc.perform(get(link(concert, "self")).accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.setlist.href").exists())
                .andExpect(jsonPath("$._links.create-setlist").doesNotExist());

        var edited = read(mvc.perform(put(link(draft, "edit-songs")).contentType("application/json")
                        .accept(HAL).content("""
                        {"songs":["First Light","Last Train","First Light"]}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songs[0]").value("First Light"))
                .andExpect(jsonPath("$.songs[1]").value("Last Train"))
                .andExpect(jsonPath("$.songs[2]").value("First Light")));

        // Read it back in a separate request to check persistent song order.
        mvc.perform(get(link(draft, "self")).accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songs[1]").value("Last Train"))
                .andExpect(jsonPath("$.songs[2]").value("First Light"));

        mvc.perform(post(link(edited, "publish")).accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$._links.edit-songs").doesNotExist())
                .andExpect(jsonPath("$._links.publish").doesNotExist());
        mvc.perform(get(link(draft, "self")).accept(HAL))
                .andExpect(jsonPath("$.status").value("PUBLISHED"));
        assertThat(output.getOut()).contains("Setlist " + draft.get("id").asLong() + " published for concert");

        // Hiding a link is not enough: stale clients must also be rejected.
        mvc.perform(put(link(draft, "edit-songs")).contentType("application/json")
                        .content("{\"songs\":[\"Another Song\"]}"))
                .andExpect(status().isConflict());
        mvc.perform(post(link(edited, "publish"))).andExpect(status().isConflict());
    }

    @Test
    void rejectsEmptyPublicationAndDuplicateSetlists() throws Exception {
        var concert = createConcert(createArtist(URI.create("/api/artists")).get("id").asLong());
        var draft = read(mvc.perform(post(link(concert, "create-setlist")).accept(HAL))
                .andExpect(status().isCreated()));
        mvc.perform(post(link(draft, "self").getPath() + "/publish"))
                .andExpect(status().isConflict());
        mvc.perform(post(link(concert, "create-setlist"))).andExpect(status().isConflict());
    }

    @Test
    void validatesRequestBodiesAndReturnsNotFound() throws Exception {
        mvc.perform(post("/api/artists").contentType("application/json")
                        .content("{\"name\":\" \",\"country\":\"Austria\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
        mvc.perform(get("/api/setlists/999999999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/concerts").contentType("application/json")
                        .content("""
                        {"artistId":999999999,"venue":"Hall","city":"Vienna","concertDate":"2025-11-15"}
                        """))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/artists").contentType("application/json").content("{"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void checksSongValidationAndAllowsReplacingTheWholeList() throws Exception {
        var concert = createConcert(createArtist(URI.create("/api/artists")).get("id").asLong());
        var draft = read(mvc.perform(post(link(concert, "create-setlist")).accept(HAL)));
        var edit = link(draft, "edit-songs");
        mvc.perform(put(edit).contentType("application/json").content("{\"songs\":[\" \" ]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put(edit).contentType("application/json").content("{\"songs\":[null]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put(edit).contentType("application/json").content("{\"songs\":[\"One\",\"Two\"]}"))
                .andExpect(status().isOk());
        mvc.perform(put(edit).contentType("application/json").accept(HAL).content("{\"songs\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.publish").doesNotExist());
        mvc.perform(get(link(draft, "self")).accept(HAL))
                .andExpect(jsonPath("$.songs").isEmpty());
    }

    @Test
    void artistWithoutConcertsStillHasACollectionLink() throws Exception {
        var artist = createArtist(URI.create("/api/artists"));
        mvc.perform(get(link(artist, "concerts")).accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.concerts").isEmpty());
    }

    private JsonNode createArtist(URI uri) throws Exception {
        return read(mvc.perform(post(uri).contentType("application/json").accept(HAL)
                        .content("{\"name\":\"Northern Lights\",\"country\":\"Austria\"}"))
                .andExpect(status().isCreated()));
    }

    private JsonNode createConcert(long artistId) throws Exception {
        return read(mvc.perform(post("/api/concerts").contentType("application/json").accept(HAL)
                        .content("""
                        {"artistId":%d,"venue":"Small Hall","city":"Vienna","concertDate":"2025-11-15"}
                        """.formatted(artistId)))
                .andExpect(status().isCreated()));
    }

    private JsonNode read(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsString());
    }

    private URI link(JsonNode resource, String rel) {
        String href = resource.path("_links").path(rel).path("href").asText();
        assertThat(href).as("link %s", rel).isNotBlank();
        return URI.create(href);
    }
}
