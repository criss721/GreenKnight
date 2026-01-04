package com.freestyler.greenknight.multiplayer.clientMessages;

public class ClientMessages {

    // Client message flags
    public static final short CLIENT_MESSAGE_ADD_SPRITE    = Short.MIN_VALUE;
    public static final short CLIENT_MESSAGE_REMOVE_SPRITE = CLIENT_MESSAGE_ADD_SPRITE + 1;
    public static final short CLIENT_MESSAGE_MOVE_SPRITE   = CLIENT_MESSAGE_REMOVE_SPRITE + 1;
    public static final short CLIENT_MESSAGE_MOVE_CIRCLE   = CLIENT_MESSAGE_MOVE_SPRITE + 1;
    public static final short CLIENT_MESSAGE_MOVE_BOX      = CLIENT_MESSAGE_MOVE_CIRCLE + 1;
    public static final short CLIENT_MESSAGE_TIMER         = CLIENT_MESSAGE_MOVE_BOX + 1;
    public static final short CLIENT_MESSAGE_TIMER2        = CLIENT_MESSAGE_TIMER + 1;
    public static final short CLIENT_MESSAGE_FAST          = CLIENT_MESSAGE_TIMER2 + 1;
    public static final short CLIENT_MESSAGE_FIRE1         = CLIENT_MESSAGE_FAST + 1;
    public static final short CLIENT_MESSAGE_FIRE2         = CLIENT_MESSAGE_FIRE1 + 1;
    public static final short CLIENT_MESSAGE_SPELL1        = CLIENT_MESSAGE_FIRE2 + 1;
    public static final short CLIENT_MESSAGE_SPELL2        = CLIENT_MESSAGE_SPELL1 + 1;
    public static final short CLIENT_MESSAGE_MSG           = CLIENT_MESSAGE_SPELL2 + 1;

    // We'll need to obtain the number of flags that the client has
    // as our server flags should increment off this value. We should not
    // mix client message flags with server message flags as this will lead to
    // ClassCastExceptions from the message pool
    public static final int   CLIENT_FLAG_COUNT            = CLIENT_MESSAGE_MSG + 1;

}