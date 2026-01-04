package com.freestyler.greenknight.multiplayer.serverMessages;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import org.andengine.extension.multiplayer.protocol.adt.message.server.ServerMessage;


/**
 * @author Javad
 * Jan 20, 2017 3:16:08 PM
 */
public class FastServerMessage extends ServerMessage {

    boolean hero;
    boolean status;


    // Empty constructor needed for message pool allocation
    public FastServerMessage() {
        // Do nothing...
    }


    // Constructor
    public FastServerMessage(boolean pHero, boolean pStatus) {
        hero = pHero;
        status = pStatus;
    }


    // A Setter is needed to change values when we obtain a message from the message pool
    public void set(boolean pHero, boolean pStatus) {
        hero = pHero;
        status = pStatus;
    }


    public boolean getStatus() {
        return status;
    }


    public boolean getHero() {
        return hero;
    }


    // Get the message flag
    @Override
    public short getFlag() {
        return ServerMessages.SERVER_MESSAGE_FAST;
    }


    // Apply the read data to the message's member variables
    @Override
    protected void onReadTransmissionData(DataInputStream pDataInputStream) throws IOException {
        hero = pDataInputStream.readBoolean();
        status = pDataInputStream.readBoolean();
    }


    // Write the message's member variables to the output stream
    @Override
    protected void onWriteTransmissionData(DataOutputStream pDataOutputStream) throws IOException {
        pDataOutputStream.writeBoolean(hero);
        pDataOutputStream.writeBoolean(status);
    }
}