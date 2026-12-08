# Encore — Concert & Setlist API

Encore is a small Java backend for keeping track of concerts and the songs played at them. An artist can have several concerts, and each concert can have one setlist. A setlist is editable until it is published.

The main idea is to let clients discover what they can do next through links in the response, rather than hard-coding every URL.

## What it does

- Create artists and browse their concerts.
- Register concerts with a venue, city and date.
- Create a draft setlist and replace its ordered list of songs.
- Publish a non-empty setlist. Published setlists are read-only.
- Navigate between resources using HAL links.
- Log a publication event after the database transaction commits.

## Stack

Java 17, Spring Boot 3.5.16, Spring MVC, Spring HATEOAS, Spring Data JPA, MySQL 8.4, Flyway, Maven, JUnit 5, MockMvc and Testcontainers.

## Run locally

You need JDK 17 or newer, Maven 3.9+ and Docker with the Compose plugin. Python 3 is optional for the demo script.

From the repository root:

```bash
docker compose up -d --wait
mvn spring-boot:run
```

Open `http://localhost:8080/api` or send a request:

```bash
curl -H 'Accept: application/hal+json' http://localhost:8080/api
```

Flyway creates the tables on startup. The database is stored in a Docker volume, so stopping the containers does not remove your concerts. The application and database listen on localhost by default.

If you already have MySQL, create a database named `encore` and set `DB_URL`, `DB_USER` and `DB_PASSWORD` before starting the app. Defaults in `application.yml` and `compose.yaml` are for local development only. If you change the password in a Compose `.env` file, export the same `DB_PASSWORD` for Maven as well. If port 3306 is already in use, change the host port in `compose.yaml` and update `DB_URL` accordingly.

Stop the database with `docker compose down`. To intentionally remove all local data, use `docker compose down -v`.

## Try the API

With the application running, open a second terminal and run:

```bash
python3 scripts/demo.py
```

On Windows, use `py scripts/demo.py` if `python3` is not available. The script creates fictional sample data, follows the links returned by the API, and prints the published setlist. It does not assume any database IDs. Each run creates new sample records.

You can also use `requests.http` in IntelliJ IDEA or VS Code with a REST client extension. The requests are arranged in the order they should be sent.

### Why HATEOAS?

A client starts at `/api`, discovers the artist and concert collections, then follows a concert's `create-setlist` link. When songs are added, the server provides a `publish` link. Once the setlist is published, neither `edit-songs` nor `publish` is returned.

Example response for a draft that is ready to publish (IDs are illustrative):

```json
{
  "id": 1,
  "concertId": 1,
  "status": "DRAFT",
  "songs": ["First Light", "Last Train"],
  "_links": {
    "self": {"href": "http://localhost:8080/api/setlists/1"},
    "concert": {"href": "http://localhost:8080/api/concerts/1"},
    "edit-songs": {"href": "http://localhost:8080/api/setlists/1/songs"},
    "publish": {"href": "http://localhost:8080/api/setlists/1/publish"}
  }
}
```

The published response still has `self` and `concert`, but the two action links are gone. The service also rejects attempts to use old editing or publishing URLs with HTTP 409. Hiding links alone would not enforce the business rule.

HAL describes link targets and relations, not the HTTP method or required request body. Those are documented here and in the request examples. HAL-FORMS would be a useful extension if clients needed to discover input fields and methods at runtime.

## Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api` | Entry point |
| GET | `/api/artists` | List artists |
| POST | `/api/artists` | Create artist |
| GET | `/api/artists/{id}` | Artist details and concerts link |
| GET | `/api/concerts` | List concerts, newest first |
| GET | `/api/concerts?artistId={id}` | Concerts for one artist |
| POST | `/api/concerts` | Create concert |
| GET | `/api/concerts/{id}` | Concert details |
| POST | `/api/concerts/{id}/setlist` | Create empty draft |
| GET | `/api/setlists/{id}` | Read setlist |
| PUT | `/api/setlists/{id}/songs` | Replace all songs in a draft |
| POST | `/api/setlists/{id}/publish` | Publish non-empty draft |

Create requests return `201 Created` and a `Location` header. Invalid input returns `400`, missing resources return `404`, and invalid state transitions or duplicate setlists return `409`. Errors use Spring's `ProblemDetail` format.

### Link relations

| Relation | Method | Meaning |
| --- | --- | --- |
| `self`, `artist`, `concert`, `setlist` | GET | Read the resource |
| `artists`, `concerts` | GET / POST | Browse a collection; POST only to unfiltered collection URLs |
| `create-setlist` | POST | Create a draft; no request body |
| `edit-songs` | PUT | Send `{"songs": ["Song A", "Song B"]}` |
| `publish` | POST | Publish the current draft; no request body |

## Code layout

```text
src/main/java/com/encore/setlist/
  artist/      Artist entity, repository, service, controller and response
  concert/     Concert entity, queries, service, controller and response
  setlist/     Setlist lifecycle, API model assembler and publication event
  common/      API entry point and error handling
src/main/resources/db/migration/
  V1__create_music_catalog.sql
src/test/     Domain tests and HTTP integration tests
scripts/      A small client that follows HAL links
```

The controllers deal with HTTP and hypermedia. The services own transaction boundaries and return response records instead of exposing JPA entities. Setlist enforces its state transitions itself. The ordered song list is stored using `@ElementCollection` and `@OrderColumn`, so repeated songs and performance order are preserved.

A unique database constraint enforces one setlist per concert. An optimistic-lock version protects against overlapping updates. The concert collection retrieves related setlist IDs in one query to avoid per-concert lookups.

Publishing a setlist raises `SetlistPublished`. A transactional listener logs the event only after commit. This is an in-process event, not a durable message or a separate service.

## Tests

```bash
mvn test
```

The domain tests check ordering and the publication rules. The HTTP integration tests cover the full setlist workflow, links, validation and error responses. They use H2 in MySQL compatibility mode with the same Flyway migration. The same scenarios also run against a MySQL Testcontainer when Docker is available; those tests are skipped if Docker is unavailable.

GitHub Actions runs `mvn verify` on pushes and pull requests.

## Scope and next steps

This is a local portfolio application, not a production music service. It does not have authentication, pagination, a web frontend, durable messaging or support for editing a published setlist. Artist and concert records are create/read only. The sample data is fictional.

A sensible next step is a correction workflow for published setlists. After that, a transactional outbox with RabbitMQ could make publication events available to a separate notification or search service without losing events when the application restarts.

Spring Boot 3.5.16 is the final open-source release in the 3.5 series; migrate to a supported release line before exposing this project publicly.

## References

- [Spring HATEOAS reference](https://docs.spring.io/spring-hateoas/docs/2.5.2/reference/html/)
- [Spring REST tutorial](https://spring.io/guides/tutorials/rest)
- [Spring Boot HATEOAS support](https://docs.spring.io/spring-boot/3.5/reference/web/spring-hateoas.html)
