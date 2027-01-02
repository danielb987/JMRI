package jmri.jmrix.esu;

import java.util.Comparator;
import java.util.ResourceBundle;

import javax.annotation.Nonnull;

import jmri.*;
import jmri.jmrix.ConfiguringSystemConnectionMemo;
import jmri.jmrix.DefaultSystemConnectionMemo;
import jmri.util.NamedBeanComparator;

/**
 * Lightweight class to denote that a system is active, and provide general
 * information.
 * <p>
 * Objects of specific subtypes are registered in the instance manager to
 * activate their particular system.
 *
 * @author Bob Jacobsen      Copyright (C) 2010
 * @author Daniel Bergqvist  Copyright (C) 2027
 */
public class EsuSystemConnectionMemo extends DefaultSystemConnectionMemo implements ConfiguringSystemConnectionMemo {

    /**
     * Must manually register() after construction is complete.
     * @param tc Traffic controller to be used
     */
    public EsuSystemConnectionMemo(EsuTrafficController tc) {
        super("Y", "Esu"); // NOI18N
        this.tc = tc;

        // self-registration is deferred until the command station type is set below

        // create and register the ComponentFactory for the GUI
//        InstanceManager.store(cf = new LnComponentFactory(this),
//                ComponentFactory.class);
    }

    /**
     * Must manually register() after construction is complete.
     */
    public EsuSystemConnectionMemo() {
        this("Y", "Esu"); // NOI18N
    }

    public EsuSystemConnectionMemo(@Nonnull String prefix, @Nonnull String name) {
        super(prefix, name); // NOI18N

        // create and register the ComponentFactory for the GUI
//        InstanceManager.store(cf = new LnComponentFactory(this),
//                ComponentFactory.class);
    }

    /**
     * Do both the default parent
     * {@link jmri.SystemConnectionMemo} registration,
     * and register this specific type.
     */
    @Override
    public void register() {
        super.register(); // registers general type
        InstanceManager.store(this, EsuSystemConnectionMemo.class); // also register as specific type
    }

//    ComponentFactory cf;

    private jmri.jmrix.esu.EsuTrafficController tc;
//    protected LocoNetThrottledTransmitter tm;


    /**
     * Provide access to the TrafficController for this particular connection.
     *
     * @return the Esu TrafficController
     */
    public jmri.jmrix.esu.EsuTrafficController getEsuTrafficController() {
        if (tc == null) {
            setEsuTrafficController(new EsuPacketizer(this)); // default to Packetizer TrafficController
            log.debug("Auto create of EsuTrafficController for initial configuration");
        }
        return tc;
    }

    public void setEsuTrafficController(jmri.jmrix.esu.EsuTrafficController lt) {
        this.tc = lt;
    }
/*
    public DefaultProgrammerManager getProgrammerManager() {
        return (DefaultProgrammerManager) classObjectMap.computeIfAbsent(DefaultProgrammerManager.class,(Class<?> c) -> new LnProgrammerManager(this));
    }

    public void setProgrammerManager(DefaultProgrammerManager p) {
        store(p,DefaultProgrammerManager.class);
    }

    /**
     * Configure the programming manager and "command station" objects.
     *
     * @param type               Command station type, used to configure various
     *                           operations
     *./
    public void configureCommandStation(LnCommandStationType type) {

        // create and install SlotManager
        if (sm != null) {
            log.error("Installing SlotManager twice", new Exception("TraceBack"));
        }
        sm = type.getSlotManager(tc);
        if (sm != null) {
            sm.setThrottledTransmitter(tm);

            sm.setCommandStationType(type);
            sm.setSystemConnectionMemo(this);

            // store as CommandStation object
            InstanceManager.store(sm, jmri.CommandStation.class);
            store(sm, jmri.CommandStation.class);
        }

    }

    /**
     * Configure the common managers for Esu connections. This puts the
     * common manager config in one place.
     */
    @Override
    public void configureManagers() {

        // the speed and direction of every throttle's locos, for train tracking
//        getLocoSpeedSource();

        InstanceManager.store(getPowerManager(), PowerManager.class);
/*
        InstanceManager.setThrottleManager(
                getThrottleManager());
/*
        DefaultProgrammerManager programmerManager = getProgrammerManager();

        if (programmerManager.isAddressedModePossible()) {
            store(programmerManager, AddressedProgrammerManager.class);
            InstanceManager.store(programmerManager, AddressedProgrammerManager.class);
        }
        if (programmerManager.isGlobalProgrammerAvailable()) {
            store(getProgrammerManager(), GlobalProgrammerManager.class);
            InstanceManager.store(getProgrammerManager(), GlobalProgrammerManager.class);
        }
*/

        // register this SystemConnectionMemo to connect to rest of system
        register();
    }

    /**
     * The speed and direction commanded for every loco on this connection,
     * whichever throttle drives it. Made, and stored in the InstanceManager,
     * when first asked for.
     *
     * @return the source, or null if the connection is disabled
     * @since 5.19.3
     *./
    public LnLocoSpeedSource getLocoSpeedSource() {
        if (getDisabled()) {
            return null;
        }
        LnLocoSpeedSource s = (LnLocoSpeedSource) classObjectMap.get(LocoSpeedSource.class);
        if (s == null) {
            s = new LnLocoSpeedSource(this);
            store(s, LocoSpeedSource.class);
            InstanceManager.store(s, LocoSpeedSource.class);
        }
        return s;
    }
*/
    public EsuPowerManager getPowerManager() {
        if (getDisabled()) {
            return null;
        }
        return (EsuPowerManager) classObjectMap.computeIfAbsent(PowerManager.class,(Class<?> c) -> new EsuPowerManager(this));
    }
/*
    public ThrottleManager getThrottleManager() {
        if (getSlotManager() != null) {
            log.debug("GetThrottleManager for {}", getSlotManager().getCommandStationType());
        }
        if (getDisabled()) {
            return null;
        }
        ThrottleManager throttleManager = get(ThrottleManager.class);
        if (throttleManager == null && getSlotManager() != null) {
            // ask command station type for specific throttle manager
            LnCommandStationType cmdstation = getSlotManager().getCommandStationType();
            log.debug("getThrottleManager constructs for {}", cmdstation.getName());
            throttleManager = cmdstation.getThrottleManager(this);
            assert throttleManager != null;
            log.debug("result was type {}", throttleManager.getClass());
            store(throttleManager,ThrottleManager.class);
        }
        return throttleManager;
    }

    public void setThrottleManager(ThrottleManager t) {
        store(t,ThrottleManager.class);
    }
*/
    @Override
    protected ResourceBundle getActionModelResourceBundle() {
        throw new RuntimeException("Not supported yet");
//        return ResourceBundle.getBundle("jmri.jmrix.loconet.LocoNetActionListBundle");
    }

    @Override
    public <B extends NamedBean> Comparator<B> getNamedBeanComparator(Class<B> type) {
        return new NamedBeanComparator<>();
    }

    @Override
    public void dispose() {
        EsuPowerManager pm = (EsuPowerManager) classObjectMap.get(PowerManager.class);
        InstanceManager.deregister(this, EsuSystemConnectionMemo.class);
//        if (cf != null) {
//            InstanceManager.deregister(cf, ComponentFactory.class);
//            cf = null;
//        }
/*
        ThrottleManager throttleManager = get(ThrottleManager.class);
        if (throttleManager != null) {
            if (throttleManager instanceof LnThrottleManager) {
                InstanceManager.deregister(((LnThrottleManager) throttleManager), LnThrottleManager.class);
            } else if (throttleManager instanceof DebugThrottleManager) {
                InstanceManager.deregister(((DebugThrottleManager) throttleManager), DebugThrottleManager.class);
            }
            deregister(throttleManager,ThrottleManager.class);
        }
/*
        LnLocoSpeedSource speedSource = (LnLocoSpeedSource) classObjectMap.get(LocoSpeedSource.class);
        if (speedSource != null) {
            InstanceManager.deregister(speedSource, LocoSpeedSource.class);
            deregister(speedSource, LocoSpeedSource.class);
            speedSource.dispose();
        }
*//*
        if (tm != null){
            tm.dispose();
            tm = null;
        }
/*
        if (sm != null){
            sm.dispose();
            sm = null;
        }
        if (tc != null){
            tc.dispose();
            tc = null;
        }
*/
        if (pm != null){
            pm.dispose();
        }

        super.dispose();
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EsuSystemConnectionMemo.class);

}
