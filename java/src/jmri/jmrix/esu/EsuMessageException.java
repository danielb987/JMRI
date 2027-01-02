package jmri.jmrix.esu;

import jmri.JmriException;

/**
 * Exception to indicate a problem assembling a Esu message.
 *
 * @author Bob Jacobsen Copyright (C) 2001, 2008
 */
public class EsuMessageException extends JmriException {

    public EsuMessageException(String s) {
        super(s);
    }

    public EsuMessageException() {
    }
}
