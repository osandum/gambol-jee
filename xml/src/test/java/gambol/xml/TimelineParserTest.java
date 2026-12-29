package gambol.xml;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import javax.xml.XMLConstants;
import javax.xml.validation.SchemaFactory;
import static org.junit.Assert.*;
import org.junit.Test;

public class TimelineParserTest {

    @Test
    public void parseTimeline76478() throws Exception {
        Unmarshaller um = JAXBContext.newInstance(Timeline.class).createUnmarshaller();
        um.setSchema(SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(getClass().getResource("/gambol.xsd")));
        Timeline timeline = (Timeline)um.unmarshal(getClass().getResource("/sample/timeline-76478.xml"));

        assertEquals("DIU:2318:76478", timeline.getSourceRef());
        assertEquals(5, timeline.getEntries().size());

        TimelineEntry comment = timeline.getEntries().get(0);
        assertEquals(TimelineEntryType.COMMENT, comment.getType());
        assertEquals("Vi er klar til dagens kamp", comment.getText());
        assertNull(comment.getSide());

        TimelineEntry attempt = timeline.getEntries().get(4);
        assertEquals(TimelineEntryType.GWS_SAVE, attempt.getType());
        assertEquals(FixtureSideRole.AWAY, attempt.getSide());
        assertEquals(Integer.valueOf(12), attempt.getNumber());
        assertEquals(Integer.valueOf(45), attempt.getGoalkeeper());
        assertEquals(Integer.valueOf(6), attempt.getRound());
        assertEquals("65:00", attempt.getTime());
    }
}
