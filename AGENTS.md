# AGENTS.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Gambol is an ice hockey fixture calendar and game sheet store: a Java 21 / Jakarta EE 11 WAR on WildFly 42 (Hibernate 7) with PostgreSQL. It serves a REST API, iCal feeds and a small JSF calendar UI (in Danish).

## Commands

Needs JDK 21 (`sdk env` picks it up from `.sdkmanrc`).

```sh
mvn clean install -DskipTests          # full build -> frontend/target/gambol.war
mvn test                               # unit tests (only the xml module has any)
mvn test -pl xml -Dtest=GamesheetParserTest#parseGame25977   # single test
mvn package -pl frontend -am           # one module plus the modules it depends on
```

- There are no tests against a database or a running server.
- `frontend/push-image.sh` builds everything and **pushes the image to the repository named in `GAMBOL_IMAGE`**. The tag is just the WildFly version (`wf42`) and is overwritten each time; change it in the script when the Dockerfile moves to another WildFly. It does not deploy.
- `frontend` overlays the `gambol-frontend-base` WAR (CSS, icons, scripts), fetched from the `osandum/mvn-repo` GitHub repository. Its source is not in this repo. Files in `frontend/src/main/webapp` win over the overlay; the overlay's `index.html` is excluded so that `index.jsp` is used.

## Modules

`xml` → `model` → `frontend`

- **xml** (`gambol-docs`): `gambol.xsd` is the API contract. XJC generates the `gambol.xml.*` classes into `target/`, so change the XSD or `gambol-binding.xjb`, never the generated classes.
- **model**: JPA entities (`gambol.model.*Entity`). The `*Entity_` metamodel classes used in criteria queries are generated at build time. Some generated XML enums (e.g. `ScheduleStatus`, `GamesheetStatus`) are persisted as strings, so renaming an XSD enum value also affects stored data.
- **frontend**: the WAR.
  - `gambol.ejb.App`: the one stateless EJB with practically all queries and import logic.
  - `gambol.api`: JAX-RS resources under `/gambol/rs`. Static `entity2domain` methods here map entities to XML/JSON types; the opposite direction is mostly in `App`.
  - `index.xhtml` (club list) and `calendar.xhtml` (FullCalendar 6 page that reads `/rs/club/{slug}` and `/rs/events`) are styled by `styles/site.css` and `styles/calendar.css`, not by the overlay.

## Data feed

Data comes from the separate **diu** repo (`~/diu`, i.e. `../../diu`), a shell/XSLT pipeline that scrapes Danish and Swedish stats sites and POSTs Gambol XML here:

| diu script | Endpoint | Handler |
|---|---|---|
| `bin/post-schedule.sh`, `bin/upload-tournament.sh` | `POST /rs/source/tournament` | `App.putTournamentSrc` |
| `bin/post-fixture.sh` | `POST /rs/source/gamesheet` | `App.putGamesheet` |
| `bin/post-timeline.sh` | `POST /rs/source/timeline` | `App.putTimeline` |

Its committed output, `data/<season>/<id>-schedule.xml` and `<id>-games/<id>-game.xml`, is useful as realistic input. Changes to the XSD or to these endpoints must stay compatible with diu's XSLT. Its target server is set by `SRV` in `conf/diu-rip.conf`. Check that it isn't production before running its scripts.

Import rules:

- `source-ref` is the external identity: `DIU:<tournament>` for tournaments and `DIU:<tournament>:<game>:<home-club>:<away-club>` for fixtures. `FixtureSource` parses it to build links to the source site.
- Game sheets carry only the first part (`DIU:<tournament>:<game>`), which is unique. `App.getFixtureBySourceRef` accepts both forms, and `/rs/fixture/<ref>` is the address of a game sheet. The schedule must be imported before its game sheets.
- The older by-date addresses (`/rs/2025/u20/9/3/esbjerg_odense`) still work, but fail for neutral venues and are ambiguous if two teams meet twice in a day. Don't generate them.
- A schedule upload is a full replacement: fixtures missing from it are deleted, with their events and players.
- Clubs, seasons, series and teams are created on first reference. The series slug is the tournament slug without its last `-` segment.
- Events for an unknown jersey number go to a placeholder "(ukendt)" person; number `9001` means a team penalty.
- A timeline is the live log of a game: shots, goalkeeper changes, shootout attempts, comments etc. An upload replaces the game's previous one and never touches its goals, penalties or score, which come from the game sheet. Shots can't be counted from it to get totals: not every goal is logged as a shot.
- Timeline comments are free text and can mention injuries, also of children. No resource returns them; don't add them to public output without asking.
- XML timestamps have no zone and are parsed in the JVM's default time zone.

## Database

- Hibernate runs with `hbm2ddl.auto=validate`, and the repo contains no DDL or migrations (the `schema_version` table is a leftover from Flyway). An entity mapping change needs a matching manual schema change, or deployment fails.
- All entities share the sequence `hibernate_sequence` in steps of 1, through the generator `gambol_id` declared on `ClubEntity`. New entities need `@GeneratedValue(generator = "gambol_id")`; Hibernate's default is a sequence per table.
- `lastmodified` (`@Version`) must never be null: Hibernate 7 then refuses to save the row or anything that refers to it.
- Data from before about 2017 is less regular, e.g. teams with an empty club slug. Test against old seasons too.
- Name search needs the PostgreSQL `unaccent` extension.
- `App.loadInitialData` seeds from `initial-data.yml` at startup if there are no seasons.
- The `GambolDS` datasource is created at image build time by `frontend/patches/wildfly-conf.cli` and configured with the `POSTGRES_*` environment variables in the Dockerfile.

## Deployment

Hosts, registry and rollout steps are in `AGENTS.local.md` (gitignored, only on the maintainer's machine). Read it before building or deploying an image.

## Pitfalls

- In criteria queries, collect predicates in a `List<Predicate>` and pass them to `where(...)`. Don't add to `Predicate.getExpressions()`: JPA doesn't promise that changes to that list have any effect.
- Resources with `@PathParam` fields must be `@RequestScoped`, not `@Stateless`: pooled instances keep values from earlier requests.
- Entities returned from `App` can be detached outside a transaction. Reload before touching lazy collections, as `FixtureResource.getGamesheet` does.
