package jmri.jmrix.esu.lokprogrammer;

import jmri.jmrix.esu.*;

/**
 * Override {@link jmri.jmrix.loconet.locobuffer.LocoBufferAdapter} so that it refers to the
 * (switch) settings on the LocoBuffer-USB.
 *
 * @author Bob Jacobsen Copyright (C) 2004, 2005
 */
public class LokProgrammerAdapter extends EsuPortController {

    public LokProgrammerAdapter() {
        super(new EsuSystemConnectionMemo());
        options.remove(option1Name);
    }

    public LokProgrammerAdapter(EsuSystemConnectionMemo adapterMemo) {
        super(adapterMemo);
    }

    @Override
    public String openPort(String portName, String appName) {
        // get and open the primary port
        currentSerialPort = activatePort(portName, log);
        if (currentSerialPort == null) {
            log.error("failed to connect LokProgrammer to {}", portName);
            return Bundle.getMessage("SerialPortNotFound", portName);
        }
        reportOpen(portName);

        // try to set it for communication via SerialDriver
        // find the baud rate value, configure comm options
        int baud = currentBaudNumber(mBaudRate);
        setBaudRate(currentSerialPort, baud);
        configureLeads(currentSerialPort, true, true);
        setLocalFlowControl();

        setComPortTimeouts(currentSerialPort, Blocking.READ_SEMI_BLOCKING, 100);

        // report status
        reportPortStatus(log, portName);

        opened = true;

        return null; // indicates OK return
    }

    protected void reportOpen(String portName) {
        log.info("Connecting LokProgrammer via {} {}", portName, currentSerialPort);
    }

    /**
     * Always on flow control
     */
    protected void setLocalFlowControl() {
        FlowControl flow = FlowControl.RTSCTS;
        setFlowControl(currentSerialPort, flow);
    }

    /**
     * Set up all of the other objects to operate with a LocoBuffer connected to
     * this port.
     */
    @Override
    public void configure() {

        // connect to a packetizing traffic controller
        EsuPacketizer packets = new EsuPacketizer(this.getSystemConnectionMemo());
        packets.connectPort(this);

        // create memo
        this.getSystemConnectionMemo().setEsuTrafficController(packets);
        // do the common manager config

//        this.getSystemConnectionMemo().configureCommandStation(commandStationType);
        this.getSystemConnectionMemo().configureManagers();

        // start operation
        packets.startThreads();
    }

    @Override
    public boolean status() {
        return opened;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String[] validBaudRates() {
        return new String[]{Bundle.getMessage("Baud57600")};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int[] validBaudNumbers() {
        return new int[]{57600};
    }

    @Override
    public int defaultBaudIndex() {
        return 0;
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LokProgrammerAdapter.class);

}
