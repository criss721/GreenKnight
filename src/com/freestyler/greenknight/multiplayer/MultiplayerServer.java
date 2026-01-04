package com.freestyler.greenknight.multiplayer;

import java.io.IOException;
import org.andengine.engine.Engine;
import org.andengine.extension.multiplayer.protocol.adt.message.client.IClientMessage;
import org.andengine.extension.multiplayer.protocol.adt.message.server.ServerMessage;
import org.andengine.extension.multiplayer.protocol.server.IClientMessageHandler;
import org.andengine.extension.multiplayer.protocol.server.SocketServer;
import org.andengine.extension.multiplayer.protocol.server.SocketServer.ISocketServerListener;
import org.andengine.extension.multiplayer.protocol.server.connector.ClientConnector;
import org.andengine.extension.multiplayer.protocol.server.connector.SocketConnectionClientConnector;
import org.andengine.extension.multiplayer.protocol.server.connector.SocketConnectionClientConnector.ISocketConnectionClientConnectorListener;
import org.andengine.extension.multiplayer.protocol.shared.SocketConnection;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.freestyler.greenknight.criss.G;
import com.freestyler.greenknight.multiplayer.clientMessages.AddSpriteClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.ClientMessages;
import com.freestyler.greenknight.multiplayer.clientMessages.FastClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.Fire1ClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.Fire2ClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.LevelClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.MoveBoxClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.MoveCircleClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.MoveSpriteClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.RemoveSpriteClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.Spell1ClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.Spell2ClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.Timer2ClientMessage;
import com.freestyler.greenknight.multiplayer.clientMessages.TimerClientMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.AddSpriteServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.FastServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Fire1ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Fire2ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.LevelServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.MoveBoxServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.MoveCircleServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.MoveSpriteServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.RemoveSpriteServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Spell1ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Spell2ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Timer2ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.TimerServerMessage;
import android.util.Log;


public class MultiplayerServer implements ISocketServerListener<SocketConnectionClientConnector>, ISocketConnectionClientConnectorListener {

    private static final String                           TAG  = "SERVER";

    private Engine                                        mEngine;

    // Port variable needed for clients to connect to the server
    private int                                           mServerPort;

    // Server's socket meant for handling many simultaneous connections
    private SocketServer<SocketConnectionClientConnector> mSocketServer;

    private MultiPlayerGame                               game = MultiPlayerGame.getInstance();


    // Constructor
    public MultiplayerServer(final int pServerPort, final Engine pEngine) {
        this.mServerPort = pServerPort;
        this.mEngine = pEngine;
    }

    // Server initialization method, to be called on server initialization
    private SocketConnectionClientConnector clientConnector;


    public void initServer() {
        this.mEngine.runOnUpdateThread(new Runnable() {

            @Override
            public void run() {

                // Create the SocketServer, specifying a port, client listener and 
                // a server state listener (listeners are implemented in this class)
                MultiplayerServer.this.mSocketServer = new SocketServer<SocketConnectionClientConnector>(MultiplayerServer.this.mServerPort, MultiplayerServer.this, MultiplayerServer.this) {

                    // Called when a new client connects to the server...
                    @Override
                    protected SocketConnectionClientConnector newClientConnector(SocketConnection pSocketConnection) throws IOException {

                        // Create a new client connector from the socket connection
                        clientConnector = new SocketConnectionClientConnector(pSocketConnection);

                        // Register the point-drawing client message to the new client
                        oldCode();
                        moveCircle();
                        moveBox();
                        time();
                        time2();
                        enemy();
                        fire1();
                        fire2();
                        spell1();
                        spell2();
                        msg();
                        // Return the new client connector
                        return clientConnector;
                    }
                };
                // Start the server once it's initialized
                MultiplayerServer.this.mSocketServer.start();
            }


            private void msg() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_MSG, LevelClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        try {
                            JSONObject json = new JSONObject();
                            json.put("level", game.levelLoad);
                            json.put("kill", game.mustKill);
                            JSONArray timer = new JSONArray();
                            for (float time: game.attackTimer) {
                                timer.put((int) time);
                            }
                            JSONArray enemys = new JSONArray();
                            for (int enemy: game.arrayEnemyCounter) {
                                enemys.put(enemy);
                            }
                            json.put("timer", timer);
                            json.put("enemy", enemys);

                            Log.e("MSG", "msg : " + json.toString());

                            LevelServerMessage outgoingMessage = new LevelServerMessage(json.toString());

                            sendMessage(outgoingMessage);
                        }
                        catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
            }


            private void spell1() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_SPELL1, Spell1ClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        Spell1ClientMessage incomingMessage = (Spell1ClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        Spell1ServerMessage outgoingMessage = new Spell1ServerMessage(incomingMessage.getID());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }
                });
            }


            private void spell2() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_SPELL2, Spell2ClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        Spell2ClientMessage incomingMessage = (Spell2ClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        Spell2ServerMessage outgoingMessage = new Spell2ServerMessage(incomingMessage.getID());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }
                });
            }


            private void fire1() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_FIRE1, Fire1ClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        Fire1ClientMessage incomingMessage = (Fire1ClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        Fire1ServerMessage outgoingMessage =
                                new Fire1ServerMessage(incomingMessage.getID(), incomingMessage.getIntSpriteId(), incomingMessage.getX(), incomingMessage.getY());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }

                });
            }


            private void fire2() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_FIRE2, Fire2ClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        Fire2ClientMessage incomingMessage = (Fire2ClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        Fire2ServerMessage outgoingMessage =
                                new Fire2ServerMessage(incomingMessage.getID(), incomingMessage.getIntSpriteId(), incomingMessage.getX(), incomingMessage.getY());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }

                });
            }


            private void enemy() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_FAST, FastClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        FastClientMessage incomingMessage = (FastClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        FastServerMessage outgoingMessage =
                                new FastServerMessage(incomingMessage.getHero(), incomingMessage.getStatus());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }

                });
            }


            private void time2() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_TIMER2, Timer2ClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        Timer2ClientMessage incomingMessage = (Timer2ClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        Timer2ServerMessage outgoingMessage =
                                new Timer2ServerMessage(incomingMessage.getID(), incomingMessage.getIntSpriteId(), incomingMessage.getX(), incomingMessage.getY(), incomingMessage.getVX(),
                                        incomingMessage.getVY());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }

                });
            }


            private void time() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_TIMER, TimerClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        TimerClientMessage incomingMessage = (TimerClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        TimerServerMessage outgoingMessage =
                                new TimerServerMessage(incomingMessage.getID(), incomingMessage.getIntSpriteId(), incomingMessage.getX(), incomingMessage.getY(), incomingMessage.getVX(),
                                        incomingMessage.getVY());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }

                });
            }


            private void moveBox() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_MOVE_BOX, MoveBoxClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        MoveBoxClientMessage incomingMessage = (MoveBoxClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        MoveBoxServerMessage outgoingMessage =
                                new MoveBoxServerMessage(incomingMessage.getID(), incomingMessage.getIntSpriteId(), incomingMessage.getX(), incomingMessage.getY());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }

                });
            }


            private void moveCircle() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_MOVE_CIRCLE, MoveCircleClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        MoveCircleClientMessage incomingMessage = (MoveCircleClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        MoveCircleServerMessage outgoingMessage =
                                new MoveCircleServerMessage(incomingMessage.getID(), incomingMessage.getIntSpriteId(), incomingMessage.getX(), incomingMessage.getY());
                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }

                });
            }


            private void oldCode() {
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_ADD_SPRITE, AddSpriteClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        AddSpriteClientMessage incomingMessage = (AddSpriteClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        AddSpriteServerMessage outgoingMessage =
                                new AddSpriteServerMessage(incomingMessage.getID(), incomingMessage.getX(), incomingMessage.getY(), incomingMessage.getColorId());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }

                });
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_REMOVE_SPRITE, RemoveSpriteClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        RemoveSpriteClientMessage incomingMessage = (RemoveSpriteClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        RemoveSpriteServerMessage outgoingMessage = new RemoveSpriteServerMessage(incomingMessage.getID(), incomingMessage.getIntSpriteId());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }

                });
                clientConnector.registerClientMessage(ClientMessages.CLIENT_MESSAGE_MOVE_SPRITE, MoveSpriteClientMessage.class, new IClientMessageHandler<SocketConnection>() {

                    // Handle message received by the server...
                    @Override
                    public void onHandleMessage(ClientConnector<SocketConnection> pClientConnector, IClientMessage pClientMessage) throws IOException {
                        // Obtain the class-casted client message
                        MoveSpriteClientMessage incomingMessage = (MoveSpriteClientMessage) pClientMessage;

                        // Create a new server message containing the contents of the message received
                        // from a client
                        MoveSpriteServerMessage outgoingMessage =
                                new MoveSpriteServerMessage(incomingMessage.getID(), incomingMessage.getIntSpriteId(), incomingMessage.getX(), incomingMessage.getY());

                        // Reroute message received from client to all other clients
                        sendMessage(outgoingMessage);
                    }

                });
            }
        });

    }


    // Send broadcast server message to all clients
    public void sendMessage(ServerMessage pServerMessage) {
        try {
            this.mSocketServer.sendBroadcastServerMessage(pServerMessage);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }


    // Terminate the server socket and stop the server thread
    public void terminate() {
        if (this.mSocketServer != null)
            this.mSocketServer.terminate();
    }


    // Listener - In the event of a client connecting
    @Override
    public void onStarted(ClientConnector<SocketConnection> pClientConnector) {
        Log.i(TAG, "Client Connected: " + pClientConnector.getConnection().getSocket().getInetAddress().getHostAddress());
        if ( !pClientConnector.getConnection().getSocket().getInetAddress().getHostAddress().toString().equals("127.0.0.1")) {
            //  MultiPlayerActivity.getInstance().sendServerMsgToClient();
            MultiPlayerGame.getInstance().makeEnemyAttack();
            MultiPlayerGame.getInstance().dialogServerIp.dismiss();
            MultiPlayerGame.getInstance().startTime = System.currentTimeMillis();
            G.toast("میهمان متصل شد", true);
            G.HANDLER.postDelayed(new Runnable() {

                @Override
                public void run() {
                    G.toast("برای پیروزی باید " + MultiPlayerGame.getInstance().mustKill + " دشمن رو نابود کرد", true);
                }
            }, 2000);
        }
    }


    // Listener - In the event of a client terminating the connection
    @Override
    public void onTerminated(ClientConnector<SocketConnection> pClientConnector) {
        if (pClientConnector != null) {
            //  Log.i(TAG, "Client Disconnected: " + pClientConnector.getConnection().getSocket().getInetAddress().getHostAddress());
        }
    }


    // Listener - In the event of the server starting up
    @Override
    public void onStarted(SocketServer<SocketConnectionClientConnector> pSocketServer) {
        Log.i(TAG, "Started");
    }


    // Listener - In the event of the server shutting down
    @Override
    public void onTerminated(SocketServer<SocketConnectionClientConnector> pSocketServer) {
        Log.i(TAG, "Terminated");
    }


    @Override
    public void onException(SocketServer<SocketConnectionClientConnector> pSocketServer, Throwable pThrowable) {
        Log.i(TAG, "Exception: ", pThrowable);
    }

}