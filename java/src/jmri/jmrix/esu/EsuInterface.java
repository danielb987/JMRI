package jmri.jmrix.esu;

/**
 * EsuInterface defines the general connection to a Esu layout.
 * <p>
 * Use this interface to send messages to a Esu layout. Classes implementing
 * the EsuListener interface can register here to receive incoming Esu
 * messages as events.
 * <p>
 * The jmri.jrmix.esu.EsuTrafficController provides the first implementation of
 * this interface.
 * <p>
 * EsuListener implementations registering for traffic updates cannot assume
 * that messages will be returned in any particular thread. See the
 * EsuListener doc for more background.
 *
 * @author Bob Jacobsen      Copyright (C) 2001
 * @author Daniel Bergqvist  Copyright (C) 2027
 * @see jmri.jmrix.esu.EsuListener
 * @see jmri.jmrix.esu.EsuTrafficController
 */
public interface EsuInterface {

    /*
     * Request a message be sent to the attached Esu. Return is immediate,
     * with the message being queued for eventual sending.  If you're interested
     * in a reply, you need to register a EsuListener object to watch the
     * message stream.
     *
     * @param msg message to send; will be updated with CRC
     */
    void sendEsuMessage(EsuMessage msg);

    /**
     * Request notification of things happening on the Esu.
     * <p>
     * The same listener can register multiple times with different masks.
     * (Multiple registrations with a single mask value are equivalent to a
     * single registration) Mask values are defined as class constants. Note
     * that these are bit masks, and should be OR'd, not added, if multiple
     * values are desired.
     * <p>
     * The event notification contains the received message as source, not this
     * object, so that we can notify of an incoming message to multiple places
     * and then move on.
     *
     * @param mask     The OR of the key values of messages to be reported (to
     *                 reduce traffic, provide for listeners interested in
     *                 different things)
     *
     * @param listener Object to be notified of new messages as they arrive.
     *
     */
    void addEsuListener(int mask, EsuListener listener);

    /*
     * Stop notification of things happening on the Esu. Note that mask and EsuListener
     * must match a previous request exactly.
     */
    void removeEsuListener(int mask, EsuListener listener);

    /**
     * Check whether an implementation is operational.  Returns true if
     * operational.
     *
     * @return true if implementation is operational.
     */
    boolean status();

    /**
     * Mask value to request notification of all incoming messages
     */
    int ALL = ~0;

    /**
     * Mask value to request notification of messages effecting slot status,
     * including the programming slot
     */
    int SLOTINFO = 1;

    /**
     * Mask value to request notification of messages associated with
     * programming
     */
    int PROGRAMMING = 2;

    /**
     * Mask value to request notification of messages indicating changes in
     * turnout status
     */
    int TURNOUTS = 4;

    /**
     * Mask value to request notification of messages indicating changes in
     * sensor status
     */
    int SENSORS = 8;

    /**
     * Mask value to request notification of messages associated with layout
     * power
     */
    int POWER = 16;

    /**
     * Set the system connection memo associated with this connection.
     *
     * @param m associated systemConnectionMemo object
     */
    void setSystemConnectionMemo(EsuSystemConnectionMemo m);

    /**
     * Get the system connection memo associated with this connection.
     *
     * @return the associated systemConnectionMemo object
     */
    EsuSystemConnectionMemo getSystemConnectionMemo();

}
