# Gambol

Ice hockey fixture calendar and game sheet store, live at https://gambol.sandum.net.

It serves a REST API under `/gambol/rs`, iCal feeds and a small calendar UI. It runs on WildFly with PostgreSQL. Schedules and game sheets are uploaded as XML by a separate scraper.

```sh
sdk env                  # JDK 21
mvn clean install        # -> frontend/target/gambol.war
```

See [AGENTS.md](AGENTS.md) for modules, import rules, database notes and pitfalls.
