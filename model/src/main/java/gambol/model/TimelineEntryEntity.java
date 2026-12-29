package gambol.model;

import gambol.xml.FixtureSideRole;
import gambol.xml.TimelineEntryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;

/**
 * Something logged during a game that isn't on the game sheet. Players are only
 * given by jersey number: the log isn't corrected afterwards like the sheet is,
 * and an import of the sheet may replace its players.
 */
@Entity(name = "timeline_entry")
@Table(uniqueConstraints = @UniqueConstraint(name = "timeline_entry_uk_seq", columnNames = {"fixture_id", "seq"}))
public class TimelineEntryEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(generator = "gambol_id")
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private FixtureEntity fixture;

    /** Position in the timeline: several entries can have the same game time. */
    @Column(nullable = false)
    private Integer seq;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", length = 15, nullable = false)
    private TimelineEntryType type;

    @Column(name = "game_second", nullable = false)
    private Integer gameTimeSecond;

    @Enumerated(EnumType.STRING)
    @Column(length = 4)
    private FixtureSideRole side;

    @Column(name = "jersey_number")
    private Integer jerseyNumber;

    @Column(name = "goalkeeper_number")
    private Integer goalkeeperNumber;

    /** Number of the period or the shootout attempt. */
    private Integer round;

    @Column(length = 1000)
    private String text;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FixtureEntity getFixture() {
        return fixture;
    }

    public void setFixture(FixtureEntity fixture) {
        this.fixture = fixture;
    }

    public Integer getSeq() {
        return seq;
    }

    public void setSeq(Integer seq) {
        this.seq = seq;
    }

    public TimelineEntryType getType() {
        return type;
    }

    public void setType(TimelineEntryType type) {
        this.type = type;
    }

    public Integer getGameTimeSecond() {
        return gameTimeSecond;
    }

    public void setGameTimeSecond(Integer gameTimeSecond) {
        this.gameTimeSecond = gameTimeSecond;
    }

    public FixtureSideRole getSide() {
        return side;
    }

    public void setSide(FixtureSideRole side) {
        this.side = side;
    }

    public Integer getJerseyNumber() {
        return jerseyNumber;
    }

    public void setJerseyNumber(Integer jerseyNumber) {
        this.jerseyNumber = jerseyNumber;
    }

    public Integer getGoalkeeperNumber() {
        return goalkeeperNumber;
    }

    public void setGoalkeeperNumber(Integer goalkeeperNumber) {
        this.goalkeeperNumber = goalkeeperNumber;
    }

    public Integer getRound() {
        return round;
    }

    public void setRound(Integer round) {
        this.round = round;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
