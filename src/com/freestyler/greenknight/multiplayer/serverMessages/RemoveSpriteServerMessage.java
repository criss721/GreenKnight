package com.freestyler.greenknight.multiplayer.serverMessages;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import org.andengine.extension.multiplayer.protocol.adt.message.server.ServerMessage;


/**
 * @author Javad
 * Jan 20, 2017 3:17:44 PM
 */
public class RemoveSpriteServerMessage extends ServerMessage {

    // Member variables to be read in from clients and sent to the server
    private int mID;
    private int mIntSpriteId;


    // Empty constructor needed for message pool allocation
    public RemoveSpriteServerMessage() {
        // Do nothing...
    }


    // Constructor
    public RemoveSpriteServerMessage(final int pID, final int pIntSpriteId) {
        this.mID = pID;
        this.mIntSpriteId = pIntSpriteId;
    }


    // A Setter is needed to change values when we obtain a message from the message pool
    public void set(final int pID, final int pIntSpriteId) {
        this.mID = pID;
        this.mIntSpriteId = pIntSpriteId;
    }


    // Getters
    public int getID() {
        return this.mID;
    }


    public int getIntSpriteId() {
        return this.mIntSpriteId;
    }


    // Get the message flag
    @Override
    public short getFlag() {
        return ServerMessages.SERVER_MESSAGE_REMOVE_SPRITE;
    }


    // Apply the read data to the message's member variables
    @Override
    protected void onReadTransmissionData(DataInputStream pDataInputStream) throws IOException {
        this.mID = pDataInputStream.readInt();
        this.mIntSpriteId = pDataInputStream.readInt();
    }


    // Write the message's member variables to the output stream
    @Override
    protected void onWriteTransmissionData(DataOutputStream pDataOutputStream) throws IOException {
        pDataOutputStream.writeInt(this.mID);
        pDataOutputStream.writeInt(this.mIntSpriteId);
    }
}
