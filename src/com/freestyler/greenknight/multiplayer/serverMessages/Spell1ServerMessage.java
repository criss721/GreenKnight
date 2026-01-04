package com.freestyler.greenknight.multiplayer.serverMessages;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import org.andengine.extension.multiplayer.protocol.adt.message.server.ServerMessage;


/**
 * @author Javad
 * Jan 20, 2017 3:17:02 PM
 */
public class Spell1ServerMessage extends ServerMessage {

    // Member variables to be read in from clients and sent to the server
    private int mID;


    // Empty constructor needed for message pool allocation
    public Spell1ServerMessage() {
        // Do nothing...
    }


    // Constructor
    public Spell1ServerMessage(final int pID) {
        this.mID = pID;
    }


    // A Setter is needed to change values when we obtain a message from the message pool
    public void set(final int pID) {
        this.mID = pID;

    }


    // Getters
    public int getID() {
        return this.mID;
    }


    // Get the message flag
    @Override
    public short getFlag() {
        return ServerMessages.SERVER_MESSAGE_SPELL1;
    }


    // Apply the read data to the message's member variables
    @Override
    protected void onReadTransmissionData(DataInputStream pDataInputStream) throws IOException {
        this.mID = pDataInputStream.readInt();
    }


    // Write the message's member variables to the output stream
    @Override
    protected void onWriteTransmissionData(DataOutputStream pDataOutputStream) throws IOException {
        pDataOutputStream.writeInt(this.mID);
    }
}