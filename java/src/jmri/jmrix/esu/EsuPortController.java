package jmri.jmrix.esu;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base for classes representing a Esu communications port.
 *
 * @author Bob Jacobsen      Copyright (C) 2001, 2002
 * @author Daniel Bergqvist  Copyright (C) 2027
 */
public abstract class EsuPortController extends jmri.jmrix.AbstractSerialPortController {
    // base class. Implementations will provide InputStream and OutputStream
    // objects to LnTrafficController classes, who in turn will deal in messages.

    protected EsuPortController(EsuSystemConnectionMemo connectionMemo) {
        super(connectionMemo);
        setManufacturer(EsuConnectionTypeList.ESU);
    }

    /**
     * Check that this object is ready to operate. This is a question of
     * configuration, not transient hardware status.
     */
    @Override
    public abstract boolean status();

    /**
     * Can the port accept additional characters? This might go false for short
     * intervals, but it might also stick off if something goes wrong.
     * <p>
     * Provide a default implementation for the MS100, etc.
     *
     * @return _always_ true, as we rely on the queueing in the port itself
     */
    public boolean okToSend() {
        //DANIEL
        //DANIEL
        //DANIEL
        //DANIEL
        //DANIEL
        // Check CTS???
        return true;
    }

    private final java.util.concurrent.locks.Lock lockRecover =
            new java.util.concurrent.locks.ReentrantLock();

    @Override
    public EsuSystemConnectionMemo getSystemConnectionMemo() {
        return (EsuSystemConnectionMemo) super.getSystemConnectionMemo();
    }

    private static final Logger log = LoggerFactory.getLogger(EsuPortController.class);

}
