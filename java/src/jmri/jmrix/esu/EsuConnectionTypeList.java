package jmri.jmrix.esu;

import jmri.jmrix.ConnectionTypeList;

import org.openide.util.lookup.ServiceProvider;

/**
 * Returns a list of valid ESU Connection Types
 *
 * @author Bob Jacobsen Copyright (C) 2010
 * @author Kevin Dickerson Copyright (C) 2010
  *
 */
@ServiceProvider(service = ConnectionTypeList.class)
public class EsuConnectionTypeList implements jmri.jmrix.ConnectionTypeList {

    public static final String ESU = "ESU LokProgrammer";

    @Override
    public String[] getAvailableProtocolClasses() {
        return new String[]{
            "jmri.jmrix.esu.lokprogrammer.ConnectionConfig",};
    }

    @Override
    public String[] getManufacturers() {
        return new String[]{ESU};
    }

}
