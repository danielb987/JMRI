package jmri.jmrix.esu;

/**
 * EsuListener provides the call-back interface for notification when a new
 * Esu message arrives from the layout.
 * <p>
 * Note that the EsuListener implementation cannot assume that messages will
 * be returned in any particular thread. We may eventually revisit this, as
 * returning messages in the Swing GUI thread would result in some
 * simplification of client code. We've not done that yet because we're not sure
 * that deadlocks can be avoided in that case.
 *
 * @author Bob Jacobsen      Copyright (C) 2001
 * @author Daniel Bergqvist  Copyright (C) 2027
 */
public interface EsuListener extends java.util.EventListener {

    /**
     * Member function that will be invoked by a EsuInterface implementation
     * to forward a Esu message from the layout.
     *
     * @param msg The received Esu message. Note that this same object may
     *            be presented to multiple users. It should not be modified
     *            here.
     */
    void message(EsuMessage msg);

}
