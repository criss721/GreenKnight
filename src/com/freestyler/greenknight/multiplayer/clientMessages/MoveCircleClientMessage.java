package com.freestyler.greenknight.multiplayer.clientMessages;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import org.andengine.extension.multiplayer.protocol.adt.message.client.ClientMessage;


/**
 * @author Javad
 * Jan 20, 2017 3:12:37 PM
 */
public class MoveCircleClientMessage extends ClientMessage {

    // Member variables to be read in from the server and sent to clients
    private int   mID;
    private int   mIntSpriteId;
    private float mX;
    private float mY;


    // Empty constructor needed for message pool allocation
    public MoveCircleClientMessage() {
        // Do nothing...
    }


    // Constructor
    public MoveCircleClientMessage(final int pID, final int pIntSpriteId, final float pX, final float pY) {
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
        return ClientMessages.CLIENT_MESSAGE_MOVE_CIRCLE;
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