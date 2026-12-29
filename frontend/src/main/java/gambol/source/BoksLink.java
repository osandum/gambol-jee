package gambol.source;

import gambol.model.FixtureEntity;
import gambol.model.TournamentEntity;
import java.net.URI;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Links to a game's page on Boks, e.g. /kamp/2026-12-29/2344-1900-herning-blue-fox.
 * The rules are those of the hockey-roster project: boks/address.ts for the
 * address, and SKIP in server/index.mjs for the tournaments it doesn't have.
 * If no game matches the address, Boks shows all games on that day.
 */
public class BoksLink {

    private static final String GAMES = "https://boks.isho.ckey.dk/kamp/";

    private static final ZoneId CPH = ZoneId.of("Europe/Copenhagen");

    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HHmm");

    private static final Pattern DIU_TOURNAMENT = Pattern.compile("^DIU:(\\d+):");

    private static final Pattern NOT_ON_BOKS = Pattern.compile("^u(8|10|12)\\b|skåne|^chl$");

    /** Metal Ligaen, which Boks only has for the current season. */
    private static final Pattern METAL = Pattern.compile("^liga\\b");

    /**
     * @return null if Boks doesn't have the game
     */
    public static URI forFixture(FixtureEntity fixture) {
        Matcher ref = DIU_TOURNAMENT.matcher(fixture.getSourceRef());
        if (!ref.find() || fixture.getStartTime() == null)
            return null;

        TournamentEntity tournament = fixture.getTournament();
        if (NOT_ON_BOKS.matcher(tournament.getSlug()).find())
            return null;
        if (METAL.matcher(tournament.getSlug()).find() && !tournament.getSeason().getId().equals(currentSeason()))
            return null;

        ZonedDateTime start = fixture.getStartTime().toInstant().atZone(CPH);
        return URI.create(GAMES + start.toLocalDate() + "/" + ref.group(1) + "-" + HHMM.format(start) + "-" + slug(fixture.getHomeSide().getTeam().getName()));
    }

    private static String currentSeason() {
        LocalDate today = LocalDate.now(CPH);
        return String.valueOf(today.getMonthValue() >= 7 ? today.getYear() : today.getYear() - 1);
    }

    /** E.g. "Rødovre Mighty Bulls" becomes "roedovre-mighty-bulls". */
    static String slug(String text) {
        String res = text.toLowerCase().replace("æ", "ae").replace("ø", "oe").replace("å", "aa");
        return Normalizer.normalize(res, Normalizer.Form.NFD)
                .replaceAll("[\\u0300-\\u036f]", "")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
