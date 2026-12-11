package jmri.time.implementation.configurexml;

import jmri.InstanceManager;
import jmri.configurexml.JmriConfigureXmlException;
import jmri.time.RateSetter;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.InternalTimeProvider;
import jmri.util.JUnitAppender;
import jmri.util.JUnitUtil;

import org.jdom2.Element;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for InternalTimeProviderXml. */
public class InternalTimeProviderXmlTest {

    private InternalTimeProvider clock;

    // store the clock, then change the rate to the given text, as a hand-edited file can have
    private Element storedWithRate(String rate) {
        // without the start rate option, the clock keeps the stored rate
        clock.setSetStartRate(false);
        Element element = new InternalTimeProviderXml().store(clock);
        element.getChild("rate").setText(rate);
        return element;
    }

    @Test
    public void testStoreKeepsRunningAndRateButNotTime() {
        Element element = new InternalTimeProviderXml().store(clock);
        assertNotNull(element.getChild("isRunning"), "isRunning");
        assertNotNull(element.getChild("rate"), "rate");
        assertNull(element.getChild("zonedDateTime"), "zonedDateTime");
    }

    @Test
    public void testSecondClockKeepsItsRateAndRunningState() throws Exception {
        // without the start options, another clock keeps its own values
        clock.setSetStartRun(false);
        clock.setSetStartRate(false);
        clock.stop();
        ((RateSetter) clock.getRate()).setRate(3.0);
        Element element = new InternalTimeProviderXml().store(clock);
        element.getChild("systemName").setText("IUBreakClock");
        new InternalTimeProviderXml().load(element, null);
        TimeProvider loaded = InstanceManager.getDefault(TimeProviderManager.class).getBySystemName("IUBreakClock");
        assertNotNull(loaded, "clock made by the load");
        assertFalse(loaded.isRunning(), "stopped");
        assertEquals(3.0, loaded.getRate().getRate(), 0.0001, "rate");
    }

    @Test
    public void testClockMadeByLoadRuns() throws JmriConfigureXmlException {
        Element element = new InternalTimeProviderXml().store(clock);
        element.getChild("systemName").setText("IUSecondClock");
        new InternalTimeProviderXml().load(element, null);
        TimeProvider loaded = InstanceManager.getDefault(TimeProviderManager.class).getBySystemName("IUSecondClock");
        assertNotNull(loaded, "clock made");
        assertTrue(loaded.isRunning(), "running");
    }

    @Test
    public void testLoadsStoredRate() throws JmriConfigureXmlException {
        new InternalTimeProviderXml().load(storedWithRate("4.0"), null);
        assertEquals(4.0, clock.getRate().getRate(), "rate");
    }

    @Test
    public void testOutOfRangeRateIsSkipped() throws JmriConfigureXmlException {
        new InternalTimeProviderXml().load(storedWithRate("0"), null);
        JUnitAppender.assertErrorMessageStartsWith("Stored rate 0.0 is outside");
        assertEquals(1.0, clock.getRate().getRate(), "rate unchanged");
    }

    @Test
    public void testNotANumberRateIsSkipped() throws JmriConfigureXmlException {
        new InternalTimeProviderXml().load(storedWithRate("NaN"), null);
        JUnitAppender.assertErrorMessageStartsWith("Stored rate NaN is outside");
        assertEquals(1.0, clock.getRate().getRate(), "rate unchanged");
    }

    @BeforeEach
    public void setUp() {
        JUnitUtil.setUp();
        JUnitUtil.initTimeProviderManager();
        TimeProvider tp = InstanceManager.getDefault(TimeProviderManager.class).getCurrentTimeProvider();
        clock = (InternalTimeProvider) tp;
    }

    @AfterEach
    public void tearDown() {
        JUnitUtil.tearDown();
    }

}
