package com.freestyler.greenknight.multiplayer.serverMessages;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import org.andengine.extension.multiplayer.protocol.adt.message.server.ServerMessage;


/**
 * @author Javad
 * Jan 20, 2017 3:17:02 PM
 */
public class MoveSpriteServerMessage extends ServerMessage {

    // Member variables to be read in from clients and sent to the server
    private int   mID;
    private int   mIntSpriteId;
    private float mX;
    private float mY;


    // Empty constructor needed for message pool allocation
    public MoveSpriteServerMessage() {
        // Do nothing...
    }


    // Constructor
    public MoveSpriteServerMessage(final int pID, final int pIntSpriteId, final float pX, final float pY) {
        this.mID = pID;
        this.mIntSpriteId = pIntSpriteId;
        this.mX = pX;
        this.mY = pY;
    }


    // A Setter is needed to change values when we obtain a message from the message pool
    public void set(final int pID, final int pIntSpriteId, final float pX, final float pY) {
        this.mID = pID;
        this.mIntSpriteId = pIntSpriteId;
        this.mX = pX;
        this.mY = pY;
    }


    // Getters
    public int getID() {
        return this.mID;
    }


    public int getIntSpriteId() {
        return this.mIntSpriteId;
    }


    public float getX() {
        return this.mX;
    }


    public float getY() {
        return this.mY;
    }


    // Get the message flag
    @Override
    public short getFlag() {
        return ServerMessages.SERVER_MESSAGE_MOVE_SPRITE;
    }


    // Apply the read data to the message's member variables
    @Override
    protected void onReadTransmissionData(DataInputStream pDataInputStream) throws IOException {
        this.mID = pDataInputStream.readInt();
        this.mIntSpriteId = pDataInputStream.readInt();
        this.mX = pDataInputStream.readFloat();
        this.mY = pDataInputStream.readFloat();
    }


    // Write the message's member variables to the output stream
    @Override
    protected void onWriteTransmissionData(DataOutputStream pDataOutputStream) throws IOException {
        pDataOutputStream.writeInt(this.mID);
        pDataOutputStream.writeInt(this.mIntSpriteId);
        pDataOutputStream.writeFloat(this.mX);
        pDataOutputStream.writeFloat(this.mY);
    }
}