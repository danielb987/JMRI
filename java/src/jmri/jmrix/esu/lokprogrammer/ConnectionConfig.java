package jmri.jmrix.esu.lokprogrammer;

import jmri.util.SystemType;

/**
 * Definition of objects to handle configuring a ESU LokProgrammer connection.
 *
 * @author Bob Jacobsen Copyright (C) 2001, 2003
 */
public class ConnectionConfig extends jmri.jmrix.AbstractSerialConnectionConfig {

    /**
     * Ctor for an object being created during load process; Swing init is
     * deferred.
     * @param p the SerialPortAdapter to associate with this connection
     */
    public ConnectionConfig(jmri.jmrix.SerialPortAdapter p) {
        super(p);
    }

    /**
     * Ctor for a connection configuration with no preexisting adapter.
     * {@link #setInstance()} will fill the adapter member.
     */
    public ConnectionConfig() {
        super();
    }

    @Override
    public String name() {
        return "ESU LokProgrammer"; // NOI18N
    }

    public boolean isOptList2Advanced() {
        new Exception("Daniel").printStackTrace();
        return false;
    }

    @Override
    protected void setInstance() {
        if (adapter == null) {
            adapter = new LokProgrammerAdapter();
        }
    }

    @Override
    protected String[] getPortFriendlyNames() {
        if (SystemType.isWindows()) {
            return new String[]{"Lok Programmer", "LokProgrammer"}; // NOI18N
        }
        return new String[]{};
    }

}
