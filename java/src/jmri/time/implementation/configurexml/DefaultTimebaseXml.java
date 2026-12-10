package jmri.time.implementation.configurexml;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.Date;

import jmri.InstanceManager;
import jmri.Timebase;
import jmri.Timebase.ClockInitialRunState;
import jmri.TimebaseRateException;
import jmri.configurexml.LoadAndStorePreferences;

import org.jdom2.Element;

/**
 * Store and load the Setup Fast Clock settings of a DefaultTimebase.
 * <p>
 * The settings are the start options, the hardware clock options and the
 * display options. The time providers store their own data.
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

        element.addContent(new Element("clockInitialRunState").addContent(clock.getClockInitialRunState().name()));
        element.addContent(new Element("startSetTime").addContent(yesNo(clock.getStartSetTime())));
        if (!InstanceManager.getDefault(LoadAndStorePreferences.class).isExcludeTimebase()) {
            ZonedDateTime startTime = ZonedDateTime.ofInstant(clock.getStartTime().toInstant(), ZoneId.systemDefault());
            element.addContent(new Element("startTime").addContent(startTime.toString()));
        }
        element.addContent(new Element("setRateAtStart").addContent(yesNo(clock.getSetRateAtStart())));
        element.addContent(new Element("startRate").addContent(Double.toString(clock.getStartRate())));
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
     * Load the settings in the same sequence as SimpleTimebaseXml, then open
     * the clock window and start the hardware clocks.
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

        text = shared.getChildTextTrim("clockInitialRunState");
        if (text != null) {
            try {
                ClockInitialRunState state = ClockInitialRunState.valueOf(text);
                clock.setClockInitialRunState(state);
                if (state != ClockInitialRunState.DO_NOTHING) {
                    setRun(clock, state == ClockInitialRunState.DO_START);
                }
            } catch (IllegalArgumentException e) {
                log.error("Unknown clock initial run state: {}", text);
                result = false;
            }
        }

        text = shared.getChildTextTrim("setRateAtStart");
        if (text != null) {
            clock.setSetRateAtStart(isYes(text));
        }
        text = shared.getChildTextTrim("startRate");
        if (text != null) {
            try {
                clock.setStartRate(Double.parseDouble(text));
                if (clock.getSetRateAtStart()) {
                    clock.userSetRate(clock.getStartRate());
                }
            } catch (NumberFormatException e) {
                log.error("Start rate is not a number: {}", text);
                result = false;
            } catch (TimebaseRateException e) {
                // as for the run state and the time: the current clock can refuse the rate
                log.warn("Start rate {} not applied: {}", text, e.getMessage());
            }
        }

        boolean startSetTime = isYes(shared.getChildTextTrim("startSetTime"));
        text = shared.getChildTextTrim("startTime");
        if (text != null) {
            try {
                Date startTime = Date.from(ZonedDateTime.parse(text).toInstant());
                clock.setStartSetTime(startSetTime, startTime);
                if (startSetTime) {
                    setTime(clock, startTime);
                }
            } catch (DateTimeParseException e) {
                log.error("Start time is not a ZonedDateTime: {}", text);
                result = false;
            }
        } else {
            // the Exclude Timebase preference leaves out the start time, but not this option
            clock.setStartSetTime(startSetTime, clock.getStartTime());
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

    private void setRun(Timebase clock, boolean run) {
        try {
            clock.setRun(run);
        } catch (IllegalStateException e) {
            log.warn("Start run state not applied: {}", e.getMessage());
        }
    }

    private void setTime(Timebase clock, Date time) {
        try {
            clock.setTime(time);
        } catch (IllegalStateException e) {
            log.warn("Start time not applied: {}", e.getMessage());
        }
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DefaultTimebaseXml.class);
}
