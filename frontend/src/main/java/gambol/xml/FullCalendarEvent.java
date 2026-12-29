package gambol.xml;

import java.net.URI;
import java.time.LocalDateTime;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import net.sandum.xml.XmlLocalDateTimeAdapter;

/**
 * Specialized value object used to deserialize events in a JSON-format
 * directly compatible with https://fullcalendar.io/ (version 6), which passes unknown fields on as extendedProps
 *
 * @author osa
 */
@XmlRootElement(name = "calendar-event")
@XmlAccessorType(XmlAccessType.FIELD)
public class FullCalendarEvent {
    @XmlElement
    private String id;
    private String title;

    @XmlJavaTypeAdapter(XmlLocalDateTimeAdapter.class)
    private LocalDateTime start;

    @XmlJavaTypeAdapter(XmlLocalDateTimeAdapter.class)
    private LocalDateTime end;

    private URI url;

    // The parts of the title, for calendar.js
    private String home;
    private String away;
    private String series;
    private String note;
    private Integer homeScore;
    private Integer awayScore;

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public LocalDateTime getStart() {
    return start;
  }

  public void setStart(LocalDateTime start) {
    this.start = start;
  }

  public LocalDateTime getEnd() {
    return end;
  }

  public void setEnd(LocalDateTime end) {
    this.end = end;
  }

  public URI getUrl() {
    return url;
  }

  public void setUrl(URI url) {
    this.url = url;
  }

  public String getHome() {
    return home;
  }

  public void setHome(String home) {
    this.home = home;
  }

  public String getAway() {
    return away;
  }

  public void setAway(String away) {
    this.away = away;
  }

  public String getSeries() {
    return series;
  }

  public void setSeries(String series) {
    this.series = series;
  }

  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }

  public Integer getHomeScore() {
    return homeScore;
  }

  public void setHomeScore(Integer homeScore) {
    this.homeScore = homeScore;
  }

  public Integer getAwayScore() {
    return awayScore;
  }

  public void setAwayScore(Integer awayScore) {
    this.awayScore = awayScore;
  }

  public String toString() {
    return id + "[" + start + " \"" + title + "\"]";
  }
}