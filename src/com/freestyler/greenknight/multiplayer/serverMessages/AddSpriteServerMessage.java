package com.freestyler.greenknight.multiplayer.serverMessages;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import org.andengine.extension.multiplayer.protocol.adt.message.server.ServerMessage;


/**
 * @author Javad
 * Jan 20, 2017 3:16:08 PM
 */
public class AddSpriteServerMessage extends ServerMessage {

    // Member variables to be read in from clients and sent to the server
    private int   mID;
    private float mX;
    private float mY;
    private int   mColorId;


    // Empty constructor needed for message pool allocation
    public AddSpriteServerMessage() {
        // Do nothing...
    }


    // Constructor
    public AddSpriteServerMessage(final int pID, final float pX, final float pY, final int pColorId) {
        this.mID = pID;
        this.mX = pX;
        this.mY = pY;
        this.mColorId = pColorId;
    }


    // A Setter is needed to change values when we obtain a message from the message pool
    public void set(final int pID, final float pX, final float pY, final int pColorId) {
        this.mID = pID;
        this.mX = pX;
        this.mY = pY;
        this.mColorId = pColorId;
    }


    // Getters
    public int getID() {
        return this.mID;
    }


    public float getX() {
        return this.mX;
    }


    public float getY() {
        return this.mY;
    }


    public int getColorId() {
        return this.mColorId;
    }


    // Get the message flag
    @Override
    public short getFlag() {
        return ServerMessages.SERVER_MESSAGE_ADD_SPRITE;
    }


    // Apply the read data to the message's member variables
    @Override
    protected void onReadTransmissionData(DataInputStream pDataInputStream) throws IOException {
        this.mID = pDataInputStream.readInt();
        this.mX = pDataInputStream.readFloat();
        this.mY = pDataInputStream.readFloat();
        this.mColorId = pDataInputStream.readInt();
    }


    // Write the message's member variables to the output stream
    @Override
    protected void onWriteTransmissionData(DataOutputStream pDataOutputStream) throws IOException {
        pDataOutputStream.writeInt(this.mID);
        pDataOutputStream.writeFloat(this.mX);
        pDataOutputStream.writeFloat(this.mY);
        pDataOutputStream.writeInt(this.mColorId);
    }
}