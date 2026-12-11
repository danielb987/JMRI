package jmri.time.implementation.configurexml;

import jmri.InstanceManager;
import jmri.Timebase;

import org.jdom2.Element;

/**
 * Store and load the Setup Fast Clock settings of a DefaultTimebase.
 * <p>
 * The settings are the hardware clock options and the display options. They
 * do not belong to one time provider. The time providers store their own
 * data, and the internal clock stores the start options.
 * <p>
 * The file uses the jmri.time words: the generator is the clock that the
 * others follow. The Timebase methods still say master: internalGenerator
 * stores getInternalMaster(), and generatorName stores getMasterName().
 * <p>
 * Older panel files store these settings as attributes of the timebase
 * element. {@link jmri.jmrit.simpleclock.configurexml.SimpleTimebaseXml}
 * loads them.
 */
public class DefaultTimebaseXml extends jmri.configurexml.AbstractXmlAdapter {

    @Override
    public Element store(Object o) {
        Timebase clock = (Timebase) o;

        Element element = new Element("timebase");
        element.setAttribute("class", this.getClass().getName());

        element.addContent(new Element("internalGenerator").addContent(yesNo(clock.getInternalMaster())));
        if (!clock.getInternalMaster() && clock.getMasterName() != null) {
            element.addContent(new Element("generatorName").addContent(clock.getMasterName()));
        }
        element.addContent(new Element("synchronize").addContent(yesNo(clock.getSynchronize())));
        element.addContent(new Element("correctHardware").addContent(yesNo(clock.getCorrectHardware())));
        element.addContent(new Element("use12HourDisplay").addContent(yesNo(clock.use12HourDisplay())));
        element.addContent(new Element("showStopButton").addContent(yesNo(clock.getShowStopButton())));
        element.addContent(new Element("startClockOption").addContent(Integer.toString(clock.getStartClockOption())));

        return element;
    }

    /**
     * Load the settings, then open the clock window and start the hardware
     * clocks. The internal clock loads before this and applies the start
     * options.
     */
    @Override
    public boolean load(Element shared, Element perNode) {
        boolean result = true;
        Timebase clock = InstanceManager.getDefault(Timebase.class);

        String text = shared.getChildTextTrim("internalGenerator");
        if (text != null) {
            clock.setInternalMaster(isYes(text), false);
            String generatorName = shared.getChildTextTrim("generatorName");
            if (!isYes(text) && generatorName != null) {
                clock.setMasterName(generatorName);
            }
        }
        text = shared.getChildTextTrim("synchronize");
        if (text != null) {
            clock.setSynchronize(isYes(text), false);
        }
        text = shared.getChildTextTrim("correctHardware");
        if (text != null) {
            clock.setCorrectHardware(isYes(text), false);
        }
        text = shared.getChildTextTrim("use12HourDisplay");
        if (text != null) {
            clock.set12HourDisplay(isYes(text), false);
        }
        text = shared.getChildTextTrim("showStopButton");
        if (text != null) {
            clock.setShowStopButton(isYes(text));
        }

        text = shared.getChildTextTrim("startClockOption");
        if (text != null) {
            try {
                clock.setStartClockOption(Integer.parseInt(text));
                clock.initializeClock();
            } catch (NumberFormatException e) {
                log.error("Start clock option is not a number: {}", text);
                result = false;
            }
        }

        clock.initializeHardwareClock();
        return result;
    }

    @Override
    public int loadOrder() {
        return jmri.Manager.TIMEBASE;
    }

    private static String yesNo(boolean value) {
        return value ? "yes" : "no";
    }

    private static boolean isYes(String text) {
        return "yes".equals(text);
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DefaultTimebaseXml.class);
}
