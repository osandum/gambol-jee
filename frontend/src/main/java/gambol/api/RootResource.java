package gambol.api;

import gambol.ejb.App;
import gambol.ejb.FixturesQueryParam;
import gambol.ejb.PlayersQueryParam;
import gambol.model.ClubEntity;
import gambol.model.FixtureEntity;
import gambol.model.PersonEntity;
import gambol.model.SeasonEntity;
import gambol.source.BoksLink;
import gambol.source.FixtureSource;
import gambol.util.DateParam;
import gambol.xml.Club;
import gambol.xml.Fixtures;
import gambol.xml.FullCalendarEvent;
import gambol.xml.Person;
import gambol.xml.Series;
import gambol.xml.Tournament;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.PathParam;
import jakarta.inject.Inject;
import jakarta.enterprise.inject.Instance;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import static jakarta.ws.rs.core.MediaType.*;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.DateTime;
import net.fortuna.ical4j.model.TimeZone;
import net.fortuna.ical4j.model.TimeZoneRegistry;
import net.fortuna.ical4j.model.TimeZoneRegistryFactory;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.component.VTimeZone;
import net.fortuna.ical4j.model.property.CalScale;
import net.fortuna.ical4j.model.property.Description;
import net.fortuna.ical4j.model.property.Geo;
import net.fortuna.ical4j.model.property.Location;
import net.fortuna.ical4j.model.property.ProdId;
import net.fortuna.ical4j.model.property.Uid;
import net.fortuna.ical4j.model.property.Version;
import net.fortuna.ical4j.model.property.XProperty;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author osa
 */
@RequestScoped
@Path("/")
public class RootResource {

    private final static Logger LOG = LoggerFactory.getLogger(RootResource.class);

    @EJB
    App gambol;

    @GET
    @Path("series")
    @Produces({APPLICATION_JSON, APPLICATION_XML})
    public List<Series> listAllSeries() {
        List<Series> res = new LinkedList<>();
        gambol.getSeries().stream().forEach((entity) -> {
            res.add(SeriesResource.entity2domain(entity));
        });
        return res;
    }

    @GET
    @Path("clubs")
    @Produces({APPLICATION_JSON, APPLICATION_XML})
    public List<Club> listAllClubs() {
        List<Club> res = new LinkedList<>();
        gambol.getClubs().stream().forEach((entity) -> {
            res.add(ClubResource.entity2domain(entity));
        });
        return res;
    }

    @Context
    UriInfo uriInfo;

    @GET
    @Path("tournaments")
    @Produces({APPLICATION_JSON, APPLICATION_XML})
    public List<Tournament> listAllTournaments(@Context UriInfo uriInfo) {
        List<Tournament> res = new LinkedList<>();
        gambol.getAllTournaments().stream().forEach((entity) -> {
            res.add(TournamentResource.entity2domain(entity, uriInfo));
        });
        return res; //Response.ok(res.toArray(new Tournament[0])).build();
    }

    @GET
    @Path("player")
    @Produces({APPLICATION_JSON, APPLICATION_XML})
    public List<Person> findPlayers(
            @Context UriInfo uriInfo,
            @QueryParam("name") String name,
            @QueryParam("club") String clubRef) {

        PlayersQueryParam searchParams =  playerQ(name);
        Map<PersonEntity, Map<ClubEntity, Set<SeasonEntity>>> players =
                gambol.getPlayers(searchParams);

        List<Person> res = new LinkedList<>();
        for (Map.Entry<PersonEntity, Map<ClubEntity, Set<SeasonEntity>>> ps : players.entrySet()) {
            res.add(PersonResource.entity2person(ps.getKey(), uriInfo));
        }

        return res;
    }

    @GET
    @Path("person")
    @Produces({APPLICATION_JSON, APPLICATION_XML})
    public List<Person> findPeople(
            @Context UriInfo uriInfo,
            @QueryParam("name") String name,
            @QueryParam("club") String clubRef) {

        PlayersQueryParam searchParams =  playerQ(name);
        List<PersonEntity> people = gambol.getPeople(searchParams);


        List<Person> res = new LinkedList<>();
        people.stream().forEach((entity) -> {
            res.add(PersonResource.entity2person(entity, uriInfo));
        });
        return res;
    }

    @Inject
    Instance<FixtureResource> fixtureResources;

    @Path("fixture/{sourceRef}")
    public FixtureResource getFixture(@PathParam("sourceRef") String sourceRef) {
        FixtureEntity f = gambol.getFixtureBySourceRef(sourceRef);
        if (f == null)
            throw new WebApplicationException(Response.Status.NOT_FOUND);

        FixtureResource res = fixtureResources.get();
        res.setFixture(f);
        return res;
    }

    @GET
    @Path("fixtures")
    @Produces({APPLICATION_JSON, APPLICATION_XML})
    public Response getFixtures(
            @QueryParam("start") DateParam start,
            @QueryParam("end") DateParam end,
            @QueryParam("sheet") Boolean hasGamesheet,
            @QueryParam("season") List<String> seasonId,
            @QueryParam("series") List<String> seriesId,
            @QueryParam("tournament") List<String> tournamentRef,
            @QueryParam("src") String sourcePrefix,
            @QueryParam("club") List<String> clubRef,
            @QueryParam("home") List<String> homeClubRef,
            @QueryParam("away") List<String> awayClubRef,
            @QueryParam("after") String lastFixtureRef,
            @QueryParam("reverse") Boolean reverseChrono,
            @DefaultValue("50")
            @QueryParam("max") Integer maxResults,
            @Context UriInfo uriInfo) {

        FixturesQueryParam searchParams = fixtureQ(start, end, hasGamesheet, seasonId, seriesId, tournamentRef, sourcePrefix, clubRef, homeClubRef, awayClubRef, lastFixtureRef, reverseChrono, maxResults);
        List<FixtureEntity> fixtures = gambol.getFixtures(searchParams);

        Fixtures res = new Fixtures();
        fixtures.stream().forEach((entity) -> {
            res.getFixtures().add(FixtureResource.entity2domain(entity, uriInfo));
        });

        return Response.ok(res).build();
    }

    private static Date u(DateParam p) {
        return p == null ? null : p.getValue();
    }

    private static PlayersQueryParam playerQ(String name) {
        PlayersQueryParam res = new PlayersQueryParam();
        res.setName(name);
        return res;
    }

    private static FixturesQueryParam fixtureQ(DateParam start, DateParam end, Boolean sheet, List<String> seasonId, List<String> seriesId, List<String> tournamentRef, String sourcePrefix, List<String> clubRef, List<String> homeClubRef, List<String> awayClubRef, String lastFixtureRef, Boolean reverseChrono, Integer maxResults) {
        FixturesQueryParam res = new FixturesQueryParam();
        res.setStart(u(start));
        res.setEnd(u(end));
        res.setGamesheet(sheet);
        res.setSeasonId(seasonId);
        res.setSeriesId(seriesId);
        res.setTournamentRef(tournamentRef);
        res.setSourcePrefix(sourcePrefix);
        res.setClubRef(clubRef);
        res.setHomeClubRef(homeClubRef);
        res.setAwayClubRef(awayClubRef);
        res.setLastFixtureRef(lastFixtureRef);
        res.setReverseChrono(reverseChrono);
        res.setMaxResults(maxResults);
        return res;
    }

    @GET
    @Path("events")
    @Produces(APPLICATION_JSON)
    public List<FullCalendarEvent> getFixturesFullCalendarEvents(
            @QueryParam("start") DateParam start,
            @QueryParam("end") DateParam end,
            @QueryParam("sheet") Boolean hasGamesheet,
            @QueryParam("season") List<String> seasonId,
            @QueryParam("series") List<String> seriesId,
            @QueryParam("tournament") List<String> tournamentRef,
            @QueryParam("src") String sourcePrefix,
            @QueryParam("club") List<String> clubRef,
            @QueryParam("home") List<String> homeClubRef,
            @QueryParam("away") List<String> awayClubRef,
            @QueryParam("after") String lastFixtureRef,
            @QueryParam("reverse") Boolean reverseChrono,
            @DefaultValue("50")
            @QueryParam("max") Integer maxResults) throws IOException {

        FixturesQueryParam searchParams = fixtureQ(start, end, hasGamesheet, seasonId, seriesId, tournamentRef, sourcePrefix, clubRef, homeClubRef, awayClubRef, lastFixtureRef, reverseChrono, maxResults);
        List<FixtureEntity> fixtures = gambol.getFixtures(searchParams);

        List<FullCalendarEvent> res = new LinkedList<>();
        for (FixtureEntity f : fixtures) {
            String srcRef = f.getSourceRef();

            FullCalendarEvent e = new FullCalendarEvent();
            e.setId(srcRef); // TODO: make our own opaque ref
            e.setTitle("\uD83C\uDFD2 " + f.getEventTitle());
            e.setStart(LocalDateTime.ofInstant(f.getStartTime().toInstant(), ZoneId.systemDefault()));
            e.setEnd(LocalDateTime.ofInstant(f.estimateEndTime().toInstant(), ZoneId.systemDefault()));
            e.setHome(f.getHomeSide().getTeam().getName());
            e.setAway(f.getAwaySide().getTeam().getName());
            e.setHomeScore(f.getHomeSide().getScore());
            e.setAwayScore(f.getAwaySide().getScore());
            e.setSeries(f.getTournament().getSeries().getName());
            e.setNote(StringUtils.trimToNull(f.getTitleAnnotation()));
            URI boks = BoksLink.forFixture(f);
            e.setUrl(boks != null ? boks : FixtureSource.forSourceRef(srcRef).getGamesheetUrl());

            res.add(e);
        }
        return res;
    }

    @GET
    @Path("fixtures.ics")
    @Produces("text/calendar; charset=UTF-8")
    public Response getFixturesCalendar(
            @QueryParam("start") DateParam start,
            @QueryParam("end") DateParam end,
            @QueryParam("sheet") Boolean hasGamesheet,
            @QueryParam("season") List<String> seasonId,
            @QueryParam("series") List<String> seriesId,
            @QueryParam("tournament") List<String> tournamentRef,
            @QueryParam("src") String sourcePrefix,
            @QueryParam("club") List<String> clubRef,
            @QueryParam("home") List<String> homeClubRef,
            @QueryParam("away") List<String> awayClubRef,
            @QueryParam("calname") String calname,
            @QueryParam("caldesc") String caldesc,
            @QueryParam("after") String lastFixtureRef,
            @QueryParam("reverse") Boolean reverseChrono,
            @DefaultValue("50")
            @QueryParam("max") Integer maxResults) throws IOException {

        LOG.info("### get a fixtures calendar...");

        FixturesQueryParam searchParams = fixtureQ(start, end, hasGamesheet, seasonId, seriesId, tournamentRef, sourcePrefix, clubRef, homeClubRef, awayClubRef, lastFixtureRef, reverseChrono, maxResults);
        List<FixtureEntity> fixtures = gambol.getFixtures(searchParams);

        Calendar cal = getCalendar(fixtures, calname, caldesc);

        cal.validate();

        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        new CalendarOutputter().output(cal, bo);
        bo.close();
        byte[] res = bo.toByteArray();

        String f = "";
        for (String p : clubRef)
            f += p + "-";
        for (String p : tournamentRef)
            f += p + "-";
        for (String p : seasonId)
            f += p + "-";

        return Response.ok(res)
                .header("Content-Disposition", "attachment;filename=" + f + "fixtures.ics")
                .build();
    }

    protected Calendar getCalendar(List<FixtureEntity> fixtures, String calname, String caldesc) {
        TimeZoneRegistry tzr = TimeZoneRegistryFactory.getInstance().createRegistry();
        TimeZone tz = tzr.getTimeZone("Europe/Copenhagen");
        VTimeZone vtz = tz.getVTimeZone();

        Calendar cal = new Calendar();
        cal.getComponents().add(vtz);
        cal.getProperties().add(new ProdId("-//Gambol//iCal4j 1.0//EN"));
        cal.getProperties().add(Version.VERSION_2_0);
        cal.getProperties().add(CalScale.GREGORIAN);
        if (calname != null)
            cal.getProperties().add(new XProperty("X-WR-CALNAME", calname));
        if (caldesc != null)
            cal.getProperties().add(new XProperty("X-WR-CALDESC", caldesc));
        cal.getProperties().add(new XProperty("X-PUBLISHED-TTL", "PT5M"));

        int n = 0;
        for (FixtureEntity f : fixtures) {
            DateTime start = new DateTime(f.getStartTime());
            DateTime end = new DateTime(f.estimateEndTime());
            String summary = "\uD83C\uDFD2 " + f.getEventTitle();
            VEvent evt = new VEvent(start, end, summary);

            String uid = "GAMBOL:fixture:" + f.getSourceRef();
            evt.getProperties().add(new Uid(uid));

            String description = f.getEventDescription();
            evt.getProperties().add(new Description(description));

            ClubEntity arena = f.resolveArena();
            if (!StringUtils.isEmpty(arena.getAddress()))
                evt.getProperties().add(new Location(arena.getAddress()));
            if (arena.getLatitude() != null && arena.getLongitude() != null)
                evt.getProperties().add(new Geo(arena.getLatitude(), arena.getLongitude()));

            cal.getComponents().add(evt);

            ++n;
        }

        return cal;
    }
}
