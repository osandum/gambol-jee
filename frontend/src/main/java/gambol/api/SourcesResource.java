package gambol.api;

import gambol.ejb.App;
import gambol.model.FixtureEntity;
import gambol.model.TournamentEntity;
import gambol.xml.Gamesheet;
import gambol.xml.Timeline;
import gambol.xml.Tournament;
import java.net.URI;
import jakarta.ejb.EJB;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import static jakarta.ws.rs.core.MediaType.*;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author osa
 */
@Stateless
@LocalBean
@Path("source")
public class SourcesResource {

    private final static Logger LOG = LoggerFactory.getLogger(SourcesResource.class);
    
    @EJB
    App gambol;

    @Context
    private UriInfo uriInfo;

    @POST
    @Path("tournament")
    @Consumes({APPLICATION_JSON, APPLICATION_XML})
    public Response putTournament(Tournament tt) {
        // Do the work:
        TournamentEntity t = gambol.putTournamentSrc(tt);

        // Construct resource URL:
        URI scheduleUri = addressOf(t);

        LOG.debug("schedule: {}", scheduleUri);
        
        return Response
                .created(scheduleUri)
                .entity("Upload complete. See: " + scheduleUri + "\n")
                .build();
    }

    @POST
    @Path("gamesheet")
    @Consumes({APPLICATION_JSON, APPLICATION_XML})
    public Response putGamesheet(@Valid Gamesheet gg) {
        Tournament tt = gg.getTournament();
        if (tt == null) {
            LOG.warn("# invalid gamesheet {}", gg.getSourceRef());
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .entity("Invalid gamesheet\n")
                    .build();
        }
        
        // Do the work:
        FixtureEntity f = gambol.putGamesheet(gg);

        // Construct resource URL:
        URI sheetUri = FixtureResource.addressOf(f, uriInfo);

        LOG.debug("{} {} gamesheet: {}", gg.getSourceRef(), tt.getSeason(), sheetUri);
        
        return Response
                .created(sheetUri)
                .entity("Upload complete. See: " + sheetUri + "\n")
                .build();
    }

    @POST
    @Path("timeline")
    @Consumes({APPLICATION_JSON, APPLICATION_XML})
    public Response putTimeline(Timeline tl) {
        FixtureEntity f = gambol.putTimeline(tl);

        return Response
                .created(FixtureResource.addressOf(f, uriInfo))
                .entity("Upload complete: " + tl.getEntries().size() + " timeline entries\n")
                .build();
    }

    private URI addressOf(TournamentEntity t) {
        return uriInfo.getBaseUriBuilder().path(TournamentResource.class).build(t.getSeason().getId(), t.getSlug());
    }
}
