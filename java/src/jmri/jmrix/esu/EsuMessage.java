package jmri.jmrix.esu;

import java.io.Serializable;
import java.util.Objects;

import javax.annotation.Nonnull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jmri.jmrix.AbstractMessage;

/**
 * Represents a single command or response on the Esu.
 * <p>
 * Content is represented with ints to avoid the problems with sign-extension
 * that bytes have, and because a Java char is actually a variable number of
 * bytes in Unicode.
 * <p>
 * Note that this class does not manage the upper bit of the message. By
 * convention, most Esu messages have the upper bit set on the first byte,
 * and on no other byte; but not all of them do, and that must be managed
 * elsewhere.
 * <p>
 * Note that many specific message types are created elsewhere. In general, if
 * more than one tool will need to use a particular format, it's useful to
 * refactor it to here.
 * <hr>
 * This file is part of JMRI.
 * <p>
 * JMRI is free software; you can redistribute it and/or modify it under
 * the terms of version 2 of the GNU General Public License as published
 * by the Free Software Foundation. See the "COPYING" file for a copy
 * of this license.
 * <p>
 * JMRI is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * for more details.
 * <p>
 * Some of the message formats used in this class are Copyright Digitrax, Inc.
 * and used with permission as part of the JMRI project. That permission does
 * not extend to uses in other software products. If you wish to use this code,
 * algorithm or these message formats outside of JMRI, please contact Digitrax
 * Inc for separate permission.
 *
 * @author Bob Jacobsen      Copyright (C) 2001
 * @author B. Milhaupt       Copyright (C) 2018
 * @author Daniel Bergqvist  Copyright (C) 2027
 * @see jmri.jmrix.nce.NceMessage
 * @see jmri.jmrix.AbstractMessage
 */
public class EsuMessage extends AbstractMessage implements Serializable {

    /**
     * Create a EsuMessage object without providing any
     * indication of its size or contents.
     * <p>
     * Because a Esu message requires at least a size, if
     * not actual contents, this constructor always logs an error.
     */
    public EsuMessage() {
        _nDataChars = 0;
        _dataChars = new int[1];
        log.error("EsuMessage does not allow a constructor with no argument"); // NOI18N
    }

    /**
     * Create a new object, representing a specific-length message.
     * <p>
     * Logs an error if len is less than 2
     *
     * @param len Total bytes in message, including opcode and error-detection
     *            byte.
     */
    public EsuMessage(int len) {
        if (len < 2) {
            _nDataChars = 0;
            _dataChars = new int[1];
            log.error("EsuMessage does not allow object creation if length is less than 2."); // NOI18N
            return;
        }
        _nDataChars = len;
        _dataChars = new int[len];
    }

    /**
     * Create a EsuMessage from a String
     * <p>
     * Because it is difficult to create a complete Esu object using a string,
     * this method of AbstractMessage is not supported.
     * <p>
     * This constructor always logs an error
     * @param s an unused parameter
     */
    public EsuMessage(String s) {
        _nDataChars = 0;
        _dataChars = new int[1];
        log.error("EsuMessage does not allow a constructor with a 'String' argument"); // NOI18N
    }

    /**
     * Create a message with specified contents.
     * <p>
     * This method logs an error and returns if the contents are too short to
     * represent a valid Esu message.
     *
     * @param contents The array of contents for the message. The error check
     *                 word must be present, e.g. a 4-byte message must have
     *                 four values in the array
     */
    public EsuMessage(int[] contents) {
        if (contents.length < 2) {
            _nDataChars = 0;
            _dataChars = new int[1];
            log.error("Cannot create a Esu message of length shorter than two."); // NOI18N
        }
        _nDataChars = contents.length;
        _dataChars = new int[contents.length];
        for (int i = 0; i < contents.length; i++) {
            this.setElement(i, contents[i]);
        }
    }

    /**
     * Create a message with specified contents.  Each element is forced into an
     * 8-bit value.
     * <p>
     * This method logs an error and returns if the message length is too short
     * to represent a valid Esu message.
     *
     * @param contents The array of contents for the message. The error check
     *                 word must be present, e.g. a 4-byte message must have
     *                 four values in the array
     */
    public EsuMessage(byte[] contents) {
        if (contents.length < 2) {
            _nDataChars = 0;
            _dataChars = new int[1];
            log.error("Cannot create a Esu message of length shorter than two."); // NOI18N
        }
        _nDataChars = contents.length;
        _dataChars = new int[contents.length];
        for (int i = 0; i < contents.length; i++) {
            _dataChars[i] = contents[i] & 0xFF;
        }
    }

    public EsuMessage(EsuMessage original) {
        Objects.requireNonNull(original,
                "Unable to create message by copying a null message"); // NOI18N

        _nDataChars = original.getNumDataElements();
        _dataChars = new int[_nDataChars];

        if (original.getNumDataElements() >= 0)
            System.arraycopy(original._dataChars, 0, _dataChars, 0, original.getNumDataElements());
        receivedTime = original.receivedTime;
        hasReceivedTime = original.hasReceivedTime;
    }

    private long receivedTime = 0L;
    private boolean hasReceivedTime = false;

    /**
     * Record when this message was read in full from Esu, on the
     * {@link System#nanoTime()} scale. Set by the receive thread, before the
     * message is passed on to the layout thread (Swing thread), so that the
     * time does not include waiting there. It is not part of the message's
     * contents: {@link #equals(Object)} ignores it.
     *
     * @param timeNanos the time
     * @since 5.19.1
     */
    public void setReceivedTime(long timeNanos) {
        receivedTime = timeNanos;
        hasReceivedTime = true;
    }

    /**
     * @return true if the time this message was received has been recorded
     * @since 5.19.1
     */
    public boolean hasReceivedTime() {
        return hasReceivedTime;
    }

    /**
     * Get when this message was read in full from Esu, on the
     * {@link System#nanoTime()} scale; only differences between such times
     * have a meaning.
     *
     * @return the time, or the time now if it was not recorded
     * @since 5.19.1
     */
    public long getReceivedTime() {
        return hasReceivedTime ? receivedTime : System.nanoTime();
    }

    public void setOpCode(int i) {
        _dataChars[0] = i;
    }

    public int getOpCode() {
        return _dataChars[0];
    }

    /**
     * Get a String representation of the op code in hex.
     *
     * @return string containing a hexadecimal representation of the message OpCode
     */
    public String getOpCodeHex() {
        return "0x" + Integer.toHexString(getOpCode()); // NOI18N
    }

    /**
     * Get a specific byte from the message
     * <p>
     * Logs an error and aborts if the index is beyond the length of the message.
     *
     * @param n  the byte index within the message
     * @return integer value of the byte at the index within the message
     */
    @Override
    public int getElement(int n) {
        if (n < 0 || n >= _dataChars.length) {
            log.error("reference element {} in message of {} elements: {}", // NOI18N
                    n, _dataChars.length, this); // NOI18N
            return -1;
        }
        return _dataChars[n] & 0xFF;
    }

    /**
     * Set a specific byte at a specific index in the message
     * <p>
     * Logs an error and aborts if the index is beyond the length of the message.
     *
     * @param n  the byte index within the message
     * @param v  the value to be set
     */
    @Override
    public void setElement(int n, int v) {
        if (n < 0 || n >= _dataChars.length) {
            log.error("reference element {} in message of {} elements: {}", // NOI18N
                    n, _dataChars.length, this); // NOI18N
            return;
        }
        _dataChars[n] = v & 0xFF;
    }

    /**
     * Get a String representation of the entire message in hex.
     *
     * @return a string representation containing a space-delimited set of hexadecimal
     *      values.
     */
    @Override
    public String toString() {
        int val;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < _nDataChars; i++) {
            if (i > 0) {
                sb.append(' ');
            }

            val = _dataChars[i] & 0xFF;
            sb.append(hexChars[val >> 4]);
            sb.append(hexChars[val & 0x0F]);
        }
        return sb.toString();
    }

    /**
     * Set the checksum byte(s) of this message.
     */
    public void setParity() {
/*
        // check for the D3 special case
        if ((getOpCode() == LnConstants.RE_OPC_PR3_MODE) && (getNumDataElements() > 6)) {
            // sum the D3 header separately
            int sum = 0xFF;
            for (int i = 0; i < 5; i++) {
                sum = sum ^ getElement(i);
            }
            setElement(5, sum);
            // sum back half to 0xFF
            sum = 0xFF;
            for (int i = 6; i < getNumDataElements() - 1; i++) {
                sum = sum ^ getElement(i);
            }
            setElement(getNumDataElements() - 1, sum);
            return;
        }

        // normal case - just sum entire message
        int len = getNumDataElements();
        int chksum = 0xff;  /* the seed *./

        int loop;

        for (loop = 0; loop < len - 1; loop++) {  // calculate contents for data part
            chksum ^= getElement(loop);
        }
        setElement(len - 1, chksum);  // checksum is last element of message
*/
    }

    /**
     * Check whether the message has a valid checksum.
     *
     * @return true if checksum is correct, else false
     */
    public boolean checkParity() {
/*
        int len = getNumDataElements();
        int chksum = 0xff;  /* the seed *./

        int loop;

        // check for the D3 special case
        if ((getOpCode() == LnConstants.RE_OPC_PR3_MODE) && (len > 6)) {
            // sum the D3 header separately
            int sum = 0xFF;
            for (loop = 0; loop < 5; loop++) {
                sum = sum ^ getElement(loop);
            }
            if (getElement(5) != sum) {
                return false;
            }
            // sum back half to 0xFF
            sum = 0xFF;
            for (loop = 6; loop < len - 1; loop++) {
                sum = sum ^ getElement(loop);
            }
            return getElement(len - 1) == sum;
        }

        // normal case - just sum entire message
        for (loop = 0; loop < len - 1; loop++) {  // calculate contents for data part
            chksum ^= getElement(loop);
        }
        return (chksum == getElement(len - 1));
*/
        return false;
    }

    /**
     * Two messages are the same if their entire data content is the same. We
     * ignore the error-check byte to ease comparisons before a message is
     * transmitted.
     *
     * @return true if objects contain the same message contents
     */
    @Override
    public boolean equals(Object o) {
        if (o == null) {
            return false;   // basic contract
        }
        if (!(o instanceof EsuMessage)) {
            return false;
        }
        EsuMessage m = (EsuMessage) o;
        if (m._nDataChars != this._nDataChars) {
            return false;
        }
        for (int i = 0; i < _nDataChars - 1; i++) {
            if ((m._dataChars[i] & 0xFF) != (this._dataChars[i] & 0xFF)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int r = _nDataChars;
        if (_nDataChars > 0) {
            r += _dataChars[0];
        }
        if (_nDataChars > 1) {
            r += _dataChars[1] * 128;
        }
        if (_nDataChars > 2) {
            r += _dataChars[2] * 128 * 128;
        }
        return r;
    }

    /**
     * Interprets a Esu message into a string describing the
     * message.
     * <p>
     * Where appropriate, this method presents both the JMRI "System Name" and
     * the JMRI "User Name" (where available) for messages which contain control
     * or status information for a Turnout, Sensor or Reporter.
     * <p>
     * Display of "User Name" information is acquired from the appropriate "manager",
     * via a reference to an object with an assembled "System Name".  This method
     * assumes a system connection "prefix" of "L" when assembling that system name.
     * The remainder of the assembled system name depends on the message contents -
     * message type determines which JMRI object type letter to add - "T" for turnouts,
     * "S" for sensors, and "R" for transponding reporters.
     * <p>
     * If the appropriate manager already has an object for the system name being
     * referenced, the method requests the associated user name.  If a user name is
     * returned, then the method uses that user name as part of the message.  If
     * there is no associated JMRI object configured, or if the associated JMRI
     * object does not have a user name assigned, then the method does not display
     * a user name.
     * <p>
     * The method is not appropriate when the user has multiple Esu connections
     * or when the user has a single Esu connection but has changed the connection
     * prefix to something other than the default of "L".
     *
     * @return a human readable representation of the message.
     */
    @Override
    public String toMonitorString(){
          return toMonitorString("L"); // NOI18N
    }

    /**
     * Interprets a Esu message into a string describing the
     * message when a specific connection prefix is known.
     *
     * @param prefix  the "System Name" prefix denoting the connection
     * @return a human readable representation of the message.
     */
    public String toMonitorString(@Nonnull String prefix){
        return "";
    }

    /**
     * Check if a high bit is set, usually used to store it in some other
     * location (Esu does not allow the high bit to be set in data bytes).
     *
     * @param val  value to be checked
     * @return True if the argument has the high bit set
     */
    protected static boolean highBit(int val) {
        if ((val & (~0xFF)) != 0) {
            log.error("highBit called with too large value: 0x{}", // NOI18N
                    Integer.toHexString(val));
        }
        return (0 != (val & 0x80));
    }

    protected static int lowByte(int val) {
        return val & 0xFF;
    }

    protected static int highByte(int val) {
        if ((val & (~0xFFFF)) != 0) {
            log.error("highByte called with too large value: {}", // NOI18N
                    Integer.toHexString(val));
        }
        return (val & 0xFF00) / 256;
    }

    /**
     * Two messages are the same if their masked data content is the same.
     * <br>
     * We ignore the error-check byte to ease comparisons before a message is
     * transmitted.
     *
     * @param o the Esu message to be compared against this object's message
     * @param masks an array of bytes to use to mask the corresponding bytes of
     * the messages.
     * @return true if objects contain the same message contents
     */
    public boolean equals(EsuMessage o, int[] masks) {
        if (o == null) {
            return false;   // basic contract
        }
        EsuMessage m = new EsuMessage(o);
        if (m._nDataChars != this._nDataChars) {
            return false;
        }
        if (m._nDataChars != masks.length) {
            return false;
        }
        for (int i = 0; i < _nDataChars - 1; i++) {
            if ((m._dataChars[i] & masks[i]) != (this._dataChars[i] & masks[i])) {
                return false;
            }
        }
        return true;
    }

    // Hex char array for toString conversion
    static char[] hexChars = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};

    // initialize logging
    private static final Logger log = LoggerFactory.getLogger(EsuMessage.class);

}
