package gambol.model;

import java.io.Serializable;
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author osa
 */
@Entity(name = "fixture_side")
public class FixtureSideEntity implements Serializable {

    private final static Logger LOG = LoggerFactory.getLogger(FixtureSideEntity.class);

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(generator = "gambol_id")
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @ManyToOne(optional = false)
    private TeamEntity team;

    public TeamEntity getTeam() {
        return team;
    }

    public void setTeam(TeamEntity team) {
        this.team = team;
    }

    @OneToMany(mappedBy = "side")
    @OrderBy("jerseyNumber")
    private List<FixturePlayerEntity> players;

    public List<FixturePlayerEntity> getPlayers() {
        return players;
    }

    public void setPlayers(List<FixturePlayerEntity> players) {
        this.players = players;
    }


    private Integer score;

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return "[" + id + ":" + team + "]";
    }

    public FixturePlayerEntity getPlayerByJerseyNumber(Integer n) {
        for (FixturePlayerEntity fpe : getPlayers())
            if (n.equals(fpe.getJerseyNumber()))
                return fpe;

        LOG.info("??? {} not in {}", n, team);
        return null;
    }


    public boolean isGameDetailsLoaded() {
        return !getPlayers().isEmpty();
    }
}
