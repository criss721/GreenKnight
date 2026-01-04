package com.freestyler.greenknight.multiplayer.serverMessages;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import org.andengine.extension.multiplayer.protocol.adt.message.server.ServerMessage;


/**
 * @author Javad
 * Jan 20, 2017 3:17:02 PM
 */
public class Timer2ServerMessage extends ServerMessage {

    // Member variables to be read in from clients and sent to the server
    private int   mID;
    private int   mIntSpriteId;
    private float mX;
    private float mY;
    private float mVX;
    private float mVY;


    // Empty constructor needed for message pool allocation
    public Timer2ServerMessage() {
        // Do nothing...
    }


    // Constructor
    public Timer2ServerMessage(final int pID, final int pIntSpriteId, final float pX, final float pY, final float pVX, final float pVY) {
        this.mID = pID;
        this.mIntSpriteId = pIntSpriteId;
        this.mX = pX;
        this.mY = pY;
        this.mVX = pVX;
        this.mVY = pVY;
    }


    // A Setter is needed to change values when we obtain a message from the message pool
    public void set(final int pID, final int pIntSpriteId, final float pX, final float pY, final float pVX, final float pVY) {
        this.mID = pID;
        this.mIntSpriteId = pIntSpriteId;
        this.mX = pX;
        this.mY = pY;
        this.mVX = pVX;
        this.mVY = pVY;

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


    public float getVX() {
        return this.mVX;
    }


    public float getVY() {
        return this.mVY;
    }


    // Get the message flag
    @Override
    public short getFlag() {
        return ServerMessages.SERVER_MESSAGE_TIMER2;
    }


    // Apply the read data to the message's member variables
    @Override
    protected void onReadTransmissionData(DataInputStream pDataInputStream) throws IOException {
        this.mID = pDataInputStream.readInt();
        this.mIntSpriteId = pDataInputStream.readInt();
        this.mX = pDataInputStream.readFloat();
        this.mY = pDataInputStream.readFloat();
        this.mVX = pDataInputStream.readFloat();
        this.mVY = pDataInputStream.readFloat();
    }


    // Write the message's member variables to the output stream
    @Override
    protected void onWriteTransmissionData(DataOutputStream pDataOutputStream) throws IOException {
        pDataOutputStream.writeInt(this.mID);
        pDataOutputStream.writeInt(this.mIntSpriteId);
        pDataOutputStream.writeFloat(this.mX);
        pDataOutputStream.writeFloat(this.mY);
        pDataOutputStream.writeFloat(this.mVX);
        pDataOutputStream.writeFloat(this.mVY);
    }
}