package com.freestyler.greenknight.multiplayer.serverMessages;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import org.andengine.extension.multiplayer.protocol.adt.message.server.ServerMessage;


/**
 * @author Javad
 * Jan 20, 2017 3:16:08 PM
 */
public class LevelServerMessage extends ServerMessage {

    String msg;


    // Empty constructor needed for message pool allocation
    public LevelServerMessage() {
        // Do nothing...
    }


    // Constructor
    public LevelServerMessage(String pMsg) {
        msg = pMsg;
    }


    // A Setter is needed to change values when we obtain a message from the message pool
    public void set(String pMsg) {
        msg = pMsg;
    }


    public String getMsg() {
        return msg;
    }


    // Get the message flag
    @Override
    public short getFlag() {
        return ServerMessages.SERVER_MESSAGE_MSG;
    }


    // Apply the read data to the message's member variables
    @Override
    protected void onReadTransmissionData(DataInputStream pDataInputStream) throws IOException {
        msg = pDataInputStream.readUTF();
    }


    // Write the message's member variables to the output stream
    @Override
    protected void onWriteTransmissionData(DataOutputStream pDataOutputStream) throws IOException {
        pDataOutputStream.writeUTF(msg);
    }
}