package jmri.time.implementation.configurexml;

import java.util.Objects;

import jmri.InstanceManager;
import jmri.configurexml.JmriConfigureXmlException;
import jmri.time.RateSetter;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.InternalTimeProvider;
import jmri.time.rate.configurexml.ChangeableDoubleRateXml;

import org.jdom2.Element;

/**
 * Store and load an InternalTimeProvider.
 *
 * @author Daniel Bergqvist (C) 2025
 */
public class InternalTimeProviderXml extends jmri.managers.configurexml.AbstractNamedBeanManagerConfigXML {

    @Override
    public Element store(Object o) {
        InternalTimeProvider p = (InternalTimeProvider) o;

        Element element = new Element("InternalTimeProvider");
        element.setAttribute("class", this.getClass().getName());
        element.addContent(new Element("systemName").addContent(p.getSystemName()));

        storeCommon(p, element);

        element.addContent(new Element("isRunning").addContent(p.isRunning() ? "yes" : "no"));
        ChangeableDoubleRateXml.store(p.getRate(), element);

        // The time is not stored. Without the Setup Fast Clock option to set
        // the time at start, the clock starts at the computer time, as with
        // SimpleTimebase, and the panel file does not change at each store.
        // The timebase element loads later and applies the start options to
        // the current clock.

        return element;
    }

    @Override
    public boolean load(Element shared, Element perNode) throws JmriConfigureXmlException {
        String sys = getSystemName(shared);
        String uname = getUserName(shared);

        TimeProvider tp = InstanceManager.getDefault(TimeProviderManager.class).getBySystemName(sys);

        if (tp == null) {
            InternalTimeProvider newTimeProvider = new InternalTimeProvider(sys, uname).init();
            // a new fast clock runs, as the internal clock that the manager makes does
            newTimeProvider.start();
            InstanceManager.getDefault(TimeProviderManager.class).register(newTimeProvider);
            tp = newTimeProvider;
        }

        if (!Objects.equals(uname, tp.getUserName())) {
            tp.setUserName(uname);
        }

        loadCommon(tp, shared);

        if (tp instanceof InternalTimeProvider) {
            InternalTimeProvider idt = (InternalTimeProvider)tp;

            Element elem = shared.getChild("isRunning");
            if (elem != null) {
                if (elem.getTextTrim().equals("yes")) {
                    idt.start();
                } else {
                    idt.stop();
                }
            }

            elem = shared.getChild("rate");
            if (elem != null) {
                try  {
                    double rate = Double.parseDouble(elem.getTextTrim());
                    // a hand-edited rate of 0 would otherwise freeze the clock
                    if (!idt.getRate().isRateInRange(rate)) {
                        log.error("Stored rate {} is outside {} - {}, keeping {}", rate,
                                idt.getRate().getMinimumRate(), idt.getRate().getMaximumRate(), idt.getRate().getRate());
                    } else {
                        ((RateSetter) idt.getRate()).setRate(rate);
                    }
                } catch (NumberFormatException e) {
                    log.error("Rate is not a double: {}", elem.getTextTrim());
                    return false;
                }
            }

            return true;
        } else {
            log.error("The loaded time provider is not an InternalTimeProvider: {}",
                    tp.getClass().getName());
            return false;
        }
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InternalTimeProviderXml.class);
}
