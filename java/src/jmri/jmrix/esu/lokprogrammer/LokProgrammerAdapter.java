package jmri.jmrix.esu.lokprogrammer;

import jmri.jmrix.esu.*;
import jmri.jmrix.esu.lokprogrammer.Bundle;

/**
 * Provide access to ESU LokProgrammer.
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
            log.error("failed to connect LocoBuffer to {}", portName);
            return Bundle.getMessage("SerialPortNotFound", portName);
        }
        reportOpen(portName);

        // try to set it for communication via SerialDriver
        // find the baud rate value, configure comm options
        int baud = currentBaudNumber(mBaudRate);
        setBaudRate(currentSerialPort, baud);
        configureLeads(currentSerialPort, true, false);     // RTS on, DTR off
//        configureLeads(currentSerialPort, true, true);
        setLocalFlowControl();

        setComPortTimeouts(currentSerialPort, Blocking.READ_SEMI_BLOCKING, 100);

        // report status
        reportPortStatus(log, portName);

        opened = true;

        return null; // indicates OK return
    }

    protected void reportOpen(String portName) {
        log.info("Connecting LocoBuffer-USB via {} {}", portName, currentSerialPort);
    }

    /**
     * Always on flow control
     */
    protected void setLocalFlowControl() {
//        FlowControl flow = FlowControl.RTSCTS;
        FlowControl flow = FlowControl.NONE;
        setFlowControl(currentSerialPort, flow);
    }

    /**
     * Can the port accept additional characters? The state of CTS determines
     * this, as there seems to be no way to check the number of queued bytes and
     * buffer length. This might go false for short intervals, but it might also
     * stick off if something goes wrong.
     *
     * @return an indication of whether the interface is accepting transmit messages.
     */
    @Override
    public boolean okToSend() {
        return currentSerialPort.getCTS();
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
        return new String[]{Bundle.getMessage("Baud115200")};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int[] validBaudNumbers() {
        return new int[]{115200};
    }

    @Override
    public int defaultBaudIndex() {
        return 0;
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LokProgrammerAdapter.class);

}
