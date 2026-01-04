package com.freestyler.greenknight.multiplayer.serverMessages;

import com.freestyler.greenknight.multiplayer.clientMessages.ClientMessages;


public class ServerMessages {

    // Server message flags, incrementing from the final client's flag value
    public static final short SERVER_MESSAGE_ADD_SPRITE    = ClientMessages.CLIENT_FLAG_COUNT;
    public static final short SERVER_MESSAGE_REMOVE_SPRITE = SERVER_MESSAGE_ADD_SPRITE + 1;
    public static final short SERVER_MESSAGE_MOVE_SPRITE   = SERVER_MESSAGE_REMOVE_SPRITE + 1;
    public static final short SERVER_MESSAGE_MOVE_CIRCLE   = SERVER_MESSAGE_MOVE_SPRITE + 1;
    public static final short SERVER_MESSAGE_MOVE_BOX      = SERVER_MESSAGE_MOVE_CIRCLE + 1;
    public static final short SERVER_MESSAGE_TIMER         = SERVER_MESSAGE_MOVE_BOX + 1;
    public static final short SERVER_MESSAGE_TIMER2        = SERVER_MESSAGE_TIMER + 1;
    public static final short SERVER_MESSAGE_FAST          = SERVER_MESSAGE_TIMER2 + 1;
    public static final short SERVER_MESSAGE_FIRE1         = SERVER_MESSAGE_FAST + 1;
    public static final short SERVER_MESSAGE_FIRE2         = SERVER_MESSAGE_FIRE1 + 1;
    public static final short SERVER_MESSAGE_SPELL1        = SERVER_MESSAGE_FIRE2 + 1;
    public static final short SERVER_MESSAGE_SPELL2        = SERVER_MESSAGE_SPELL1 + 1;
    public static final short SERVER_MESSAGE_MSG           = SERVER_MESSAGE_SPELL2 + 1;

}
