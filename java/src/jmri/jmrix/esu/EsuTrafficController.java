package jmri.jmrix.esu;

import java.util.ArrayList;
import java.util.Vector;

import javax.annotation.Nonnull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Abstract base class for implementations of EsuInterface.
 * <p>
 * This provides just the basic interface and some statistics support.
 *
 * @author Bob Jacobsen      Copyright (C) 2001
 * @author Daniel Bergqvist  Copyright (C) 2027
 */
public abstract class EsuTrafficController implements EsuInterface {

    /**
     * Reference to the system connection memo.
     */
    EsuSystemConnectionMemo memo = null;

    /**
     * Constructor without reference to a EsuSystemConnectionMemo.
     */
    public EsuTrafficController() {
        super();
    }

    /**
     * Constructor. Gets a reference to the EsuSystemConnectionMemo.
     *
     * @param memo connection's memo
     */
    public EsuTrafficController(EsuSystemConnectionMemo memo) {
        super();
        this.memo = memo;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setSystemConnectionMemo(EsuSystemConnectionMemo m) {
        log.debug("EsuTrafficController set memo to {}", m.getUserName());
        memo = m;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public EsuSystemConnectionMemo getSystemConnectionMemo() {
        log.debug("getSystemConnectionMemo {} called in EsuTC", memo.getUserName());
        return memo;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    abstract public boolean status();

    // The methods to implement adding and removing listeners

    // relies on Vector being a synchronized class
    protected Vector<EsuListener> listeners = new Vector<EsuListener>();

    @Override
    public synchronized void addEsuListener(int mask, @Nonnull EsuListener l) {
        java.util.Objects.requireNonNull(l);
        if (!listeners.contains(l)) {
            listeners.addElement(l);
        }
    }

    @Override
    public synchronized void removeEsuListener(int mask, @Nonnull EsuListener l) {
        java.util.Objects.requireNonNull(l);
        if (listeners.contains(l)) {
            listeners.removeElement(l);
        }
    }

    /**
     * Forward a EsuMessage to all registered listeners.
     *
     * @param m message to forward. Listeners should not modify it!
     */
    protected void notify(EsuMessage m) {
        // record statistics
        receivedMsgCount++;
        receivedByteCount += m.getNumDataElements();

        // make a copy of the listener vector for notifications; synchronized not needed once copied
        ArrayList<EsuListener> v;
        synchronized (this) {
            v = new ArrayList<>(listeners);
        }

        // forward to all listeners
        log.debug("notify of incoming Esu packet: {}", m);
        for (EsuListener client : v) {
            log.trace("  notify {} of incoming Esu packet: {}", client, m);
            client.message(m);
        }
    }

    /**
     * Is there a backlog of information for the outbound link? This includes
     * both in the program (e.g. the outbound queue) and in the Command Station
     * interface (e.g. flow control from the port).
     *
     * @return true if busy, false if nothing waiting to send
     */
    abstract public boolean isXmtBusy();

    /**
     * Reset statistics (received message count, transmitted message count,
     * received byte count).
     */
    public void resetStatistics() {
        receivedMsgCount = 0;
        transmittedMsgCount = 0;
        receivedByteCount = 0;
    }

    /**
     * Clean up any resources, particularly threads.
     * <p>
     * The object can't be used after this.
     */
    public void dispose() {}

    /**
     * Monitor the number of Esu messages received across the interface.
     * This includes the messages this client has sent.
     *
     * @return the number of messages received
     */
    public int getReceivedMsgCount() {
        return receivedMsgCount;
    }
    protected int receivedMsgCount = 0;

    /**
     * Monitor the number of bytes in Esu messages received across the
     * interface. This includes the bytes in messages this client has sent.
     *
     * @return the number of bytes received
     */
    public int getReceivedByteCount() {
        return receivedByteCount;
    }
    protected int receivedByteCount = 0;

    /**
     * Monitor the number of Esu messages transmitted across the interface.
     *
     * @return the number of messages transmitted
     */
    public int getTransmittedMsgCount() {
        return transmittedMsgCount;
    }
    protected int transmittedMsgCount = 0;

    private static final Logger log = LoggerFactory.getLogger(EsuTrafficController.class);

}
