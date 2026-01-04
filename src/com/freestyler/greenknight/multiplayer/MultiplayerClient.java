package com.freestyler.greenknight.multiplayer;

import java.io.IOException;
import java.net.Socket;
import org.andengine.engine.Engine;
import org.andengine.entity.IEntity;
import org.andengine.entity.modifier.DelayModifier;
import org.andengine.entity.modifier.IEntityModifier.IEntityModifierListener;
import org.andengine.entity.scene.Scene;
import org.andengine.extension.multiplayer.protocol.adt.message.client.ClientMessage;
import org.andengine.extension.multiplayer.protocol.adt.message.server.IServerMessage;
import org.andengine.extension.multiplayer.protocol.client.IServerMessageHandler;
import org.andengine.extension.multiplayer.protocol.client.connector.ServerConnector;
import org.andengine.extension.multiplayer.protocol.client.connector.SocketConnectionServerConnector;
import org.andengine.extension.multiplayer.protocol.client.connector.SocketConnectionServerConnector.ISocketConnectionServerConnectorListener;
import org.andengine.extension.multiplayer.protocol.shared.SocketConnection;
import org.andengine.util.math.MathUtils;
import org.andengine.util.modifier.IModifier;
import com.freestyler.greenknight.multiplayer.clientMessages.AddSpriteClientMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.FastServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Fire1ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Fire2ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.LevelServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.MoveBoxServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.MoveCircleServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.ServerMessages;
import com.freestyler.greenknight.multiplayer.serverMessages.Spell1ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Spell2ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Timer2ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.TimerServerMessage;
import android.util.Log;


public class MultiplayerClient implements ISocketConnectionServerConnectorListener {

    private static final String               TAG      = "CLIENT";

    private Engine                            mEngine;
    private Scene                             mScene;

    // Server variables
    private String                            mServerIP;
    private int                               mServerPort;

    // ServerConnector object which deals with the communication between client --> server
    private ServerConnector<SocketConnection> mServerConnector;

    // Color ID for the points to be drawn. This value can be stored
    // client-side
    private int                               mColorId = AddSpriteClientMessage.COLOR_RED;

    MultiPlayerGame                       game     = MultiPlayerGame.getInstance();


    // Constructor
    public MultiplayerClient(final String pServerIP, final int pServerPort, final Engine pEngine, final Scene pScene) {
        this.mServerIP = pServerIP;
        this.mServerPort = pServerPort;
        this.mEngine = pEngine;
        this.mScene = pScene;
    }


    // Client initialization method, to be called on client start-up
    public void initClient() {
        // A separate thread is needed for network communication
        // in order to avoid blocking on the main thread
        this.mEngine.runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                try {
                    // Create the socket with the specified Server IP and port
                    Socket socket = new Socket(MultiplayerClient.this.mServerIP, MultiplayerClient.this.mServerPort);
                    // Create the socket connection, establishing the input/output stream
                    SocketConnection socketConnection = new SocketConnection(socket);
                    // Create the server connector with the specified socket connection
                    // and client connection listener
                    MultiplayerClient.this.mServerConnector = new SocketConnectionServerConnector(socketConnection, MultiplayerClient.this);

                    // Register a server message to the with a message handler
                    moveHero1();
                    moveHero2();
                    timer();
                    timer2();
                    fast();
                    fire1();
                    fire2();
                    spell1();
                    spell2();
                    msg();
                    // Once we've created our server connector and registered our server messages,
                    // we can call start() on the server connector's connection
                    MultiplayerClient.this.mServerConnector.getConnection().start();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }


            private void msg() {
                MultiplayerClient.this.mServerConnector.registerServerMessage(ServerMessages.SERVER_MESSAGE_MSG, LevelServerMessage.class,
                        new IServerMessageHandler<SocketConnection>() {

                    // If a client receives the SERVER_MESSAGE_ADD_POINT server message,
                    // Fire the following code...
                    @Override
                    public void onHandleMessage(ServerConnector<SocketConnection> pServerConnector, IServerMessage pServerMessage) throws IOException {

                        // obtain the class casted server message
                        LevelServerMessage message = (LevelServerMessage) pServerMessage;

                        Log.i("MSG", "msg : " + message.getMsg());

                        if (game.mServer != null) {
                            if (game.mClient != null) {
                                //
                            }
                        } else if (game.mClient != null) {
                            game.manageClientLevelData(message.getMsg());
                        }
                    }
                });
            }


            private void spell1() {
                MultiplayerClient.this.mServerConnector.registerServerMessage(ServerMessages.SERVER_MESSAGE_SPELL1, Spell1ServerMessage.class,
                        new IServerMessageHandler<SocketConnection>() {

                    // If a client receives the SERVER_MESSAGE_ADD_POINT server message,
                    // Fire the following code...
                    @Override
                    public void onHandleMessage(ServerConnector<SocketConnection> pServerConnector, IServerMessage pServerMessage) throws IOException {

                        // obtain the class casted server message
                        Spell1ServerMessage message = (Spell1ServerMessage) pServerMessage;

                        switch (message.getID()) {
                            case 1:
                                spell4Ice(true);
                                break;
                            case 2:
                                spell8Fire(true);
                                break;
                            case 3:
                                rainSpell(true);
                                break;
                        }
                    }
                });
            }


            private void spell2() {
                MultiplayerClient.this.mServerConnector.registerServerMessage(ServerMessages.SERVER_MESSAGE_SPELL2, Spell2ServerMessage.class,
                        new IServerMessageHandler<SocketConnection>() {

                    // If a client receives the SERVER_MESSAGE_ADD_POINT server message,
                    // Fire the following code...
                    @Override
                    public void onHandleMessage(ServerConnector<SocketConnection> pServerConnector, IServerMessage pServerMessage) throws IOException {

                        // obtain the class casted server message
                        Spell2ServerMessage message = (Spell2ServerMessage) pServerMessage;

                        switch (message.getID()) {
                            case 1:
                                spell4Ice(false);
                                break;
                            case 2:
                                spell8Fire(false);
                                break;
                            case 3:
                                rainSpell(false);
                                break;
                        }
                    }
                });
            }


            private void spell4Ice(final boolean hero) {
                {
                    float x = 0;
                    float y = 0;
                    if (hero) {
                        x = (game.sHero1.getBody().getPosition().x * 32) - (game.sHero1.getWidth() / 4);
                        y = (game.sHero1.getBody().getPosition().y * 32) - (game.sHero1.getHeight() / 4);
                    } else {
                        x = (game.sHero2.getBody().getPosition().x * 32) - (game.sHero2.getWidth() / 4);
                        y = (game.sHero2.getBody().getPosition().y * 32) - (game.sHero2.getHeight() / 4);
                    }

                    SpellsFire sIceFire_1 = new SpellsFire(game, x, y, 67, 31, game.rSpellIce, 1, 45, game.rSpellIce_c, game.getVertexBufferObjectManager());
                    SpellsFire sIceFire_2 = new SpellsFire(game, x, y, 67, 31, game.rSpellIce, 1, 135, game.rSpellIce_c, game.getVertexBufferObjectManager());
                    SpellsFire sIceFire_3 = new SpellsFire(game, x, y, 67, 31, game.rSpellIce, 1, 225, game.rSpellIce_c, game.getVertexBufferObjectManager());
                    SpellsFire sIceFire_4 = new SpellsFire(game, x, y, 67, 31, game.rSpellIce, 1, 315, game.rSpellIce_c, game.getVertexBufferObjectManager());

                    game.scene.attachChild(sIceFire_1);
                    game.scene.attachChild(sIceFire_2);
                    game.scene.attachChild(sIceFire_3);
                    game.scene.attachChild(sIceFire_4);

                    game.soundSpellIce.play();

                    sIceFire_1.getBody().setLinearVelocity( -15, -15);
                    sIceFire_2.getBody().setLinearVelocity(15, -15);
                    sIceFire_3.getBody().setLinearVelocity(15, 15);
                    sIceFire_4.getBody().setLinearVelocity( -15, 15);
                }

                game.s4IceSpell.registerEntityModifier(new DelayModifier(0.3f, new IEntityModifierListener() {

                    @Override
                    public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


                    @Override
                    public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                        float x = 0;
                        float y = 0;
                        if (hero) {
                            x = (game.sHero1.getBody().getPosition().x * 32) - (game.sHero1.getWidth() / 4);
                            y = (game.sHero1.getBody().getPosition().y * 32) - (game.sHero1.getHeight() / 4);
                        } else {
                            x = (game.sHero2.getBody().getPosition().x * 32) - (game.sHero2.getWidth() / 4);
                            y = (game.sHero2.getBody().getPosition().y * 32) - (game.sHero2.getHeight() / 4);
                        }

                        SpellsFire sIceFire_5 = new SpellsFire(game, x, y, 67, 31, game.rSpellIce, 1, 0, game.rSpellIce_c, game.getVertexBufferObjectManager());
                        SpellsFire sIceFire_6 = new SpellsFire(game, x, y, 67, 31, game.rSpellIce, 1, 90, game.rSpellIce_c, game.getVertexBufferObjectManager());
                        SpellsFire sIceFire_7 = new SpellsFire(game, x, y, 67, 31, game.rSpellIce, 1, 180, game.rSpellIce_c, game.getVertexBufferObjectManager());
                        SpellsFire sIceFire_8 = new SpellsFire(game, x, y, 67, 31, game.rSpellIce, 1, 270, game.rSpellIce_c, game.getVertexBufferObjectManager());

                        game.scene.attachChild(sIceFire_5);
                        game.scene.attachChild(sIceFire_6);
                        game.scene.attachChild(sIceFire_7);
                        game.scene.attachChild(sIceFire_8);

                        game.soundSpellIce.play();

                        sIceFire_5.getBody().setLinearVelocity( -15, 0);
                        sIceFire_6.getBody().setLinearVelocity(0, -15);
                        sIceFire_7.getBody().setLinearVelocity(15, 0);
                        sIceFire_8.getBody().setLinearVelocity(0, 15);
                    }
                }));
            }


            private void spell8Fire(boolean hero) {
                float x = 0;
                float y = 0;
                if (hero) {
                    x = (game.sHero1.getBody().getPosition().x * 32) - (game.sHero1.getWidth() / 4);
                    y = (game.sHero1.getBody().getPosition().y * 32) - (game.sHero1.getHeight() / 4);
                } else {
                    x = (game.sHero2.getBody().getPosition().x * 32) - (game.sHero2.getWidth() / 4);
                    y = (game.sHero2.getBody().getPosition().y * 32) - (game.sHero2.getHeight() / 4);
                }

                SpellsFire sFire_1 = new SpellsFire(game, x, y, 84, 38, game.rSpellFire, 0, 22.5f, game.rSpellFire_c, game.getVertexBufferObjectManager());
                SpellsFire sFire_2 = new SpellsFire(game, x, y, 84, 38, game.rSpellFire, 0, 67.5f, game.rSpellFire_c, game.getVertexBufferObjectManager());
                SpellsFire sFire_3 = new SpellsFire(game, x, y, 84, 38, game.rSpellFire, 0, 112.5f, game.rSpellFire_c, game.getVertexBufferObjectManager());
                SpellsFire sFire_4 = new SpellsFire(game, x, y, 84, 38, game.rSpellFire, 0, 157.5f, game.rSpellFire_c, game.getVertexBufferObjectManager());
                SpellsFire sFire_5 = new SpellsFire(game, x, y, 84, 38, game.rSpellFire, 0, 202.5f, game.rSpellFire_c, game.getVertexBufferObjectManager());
                SpellsFire sFire_6 = new SpellsFire(game, x, y, 84, 38, game.rSpellFire, 0, 247.5f, game.rSpellFire_c, game.getVertexBufferObjectManager());
                SpellsFire sFire_7 = new SpellsFire(game, x, y, 84, 38, game.rSpellFire, 0, 292.5f, game.rSpellFire_c, game.getVertexBufferObjectManager());
                SpellsFire sFire_8 = new SpellsFire(game, x, y, 84, 38, game.rSpellFire, 0, 337.5f, game.rSpellFire_c, game.getVertexBufferObjectManager());

                game.scene.attachChild(sFire_1);
                game.scene.attachChild(sFire_2);
                game.scene.attachChild(sFire_3);
                game.scene.attachChild(sFire_4);
                game.scene.attachChild(sFire_5);
                game.scene.attachChild(sFire_6);
                game.scene.attachChild(sFire_7);
                game.scene.attachChild(sFire_8);

                sFire_1.getBody().setLinearVelocity(10, 4);
                sFire_2.getBody().setLinearVelocity(4, 10);
                sFire_3.getBody().setLinearVelocity( -4, 10);
                sFire_4.getBody().setLinearVelocity( -10, 4);
                sFire_5.getBody().setLinearVelocity( -10, -4);
                sFire_6.getBody().setLinearVelocity( -4, -10);
                sFire_7.getBody().setLinearVelocity(4, -10);
                sFire_8.getBody().setLinearVelocity(10, -4);
            }


            private void rainSpell(boolean hero) {
                float x = game.camera.getCenterX();
                float y = game.camera.getCenterY() - game.HEIGHT / 2;

                SpellsFire sRain_1 = new SpellsFire(game, x - 400, y, 88, 50, game.rSpellRain, 2, 90, game.rSpellRain_c, game.getVertexBufferObjectManager());
                SpellsFire sRain_2 = new SpellsFire(game, x - 300, y, 88, 50, game.rSpellRain, 2, 90, game.rSpellRain_c, game.getVertexBufferObjectManager());
                SpellsFire sRain_3 = new SpellsFire(game, x - 200, y, 88, 50, game.rSpellRain, 2, 90, game.rSpellRain_c, game.getVertexBufferObjectManager());
                SpellsFire sRain_4 = new SpellsFire(game, x - 100, y, 88, 50, game.rSpellRain, 2, 90, game.rSpellRain_c, game.getVertexBufferObjectManager());
                SpellsFire sRain_5 = new SpellsFire(game, x, y, 88, 50, game.rSpellRain, 2, 90, game.rSpellRain_c, game.getVertexBufferObjectManager());
                SpellsFire sRain_6 = new SpellsFire(game, x + 100, y, 88, 50, game.rSpellRain, 2, 90, game.rSpellRain_c, game.getVertexBufferObjectManager());
                SpellsFire sRain_7 = new SpellsFire(game, x + 200, y, 88, 50, game.rSpellRain, 2, 90, game.rSpellRain_c, game.getVertexBufferObjectManager());
                SpellsFire sRain_8 = new SpellsFire(game, x + 300, y, 88, 50, game.rSpellRain, 2, 90, game.rSpellRain_c, game.getVertexBufferObjectManager());

                game.scene.attachChild(sRain_1);
                game.scene.attachChild(sRain_2);
                game.scene.attachChild(sRain_3);
                game.scene.attachChild(sRain_4);
                game.scene.attachChild(sRain_5);
                game.scene.attachChild(sRain_6);
                game.scene.attachChild(sRain_7);
                game.scene.attachChild(sRain_8);

                sRain_1.getBody().setLinearVelocity(0, (float) ((Math.random() * 3) + 1) * 10);
                sRain_2.getBody().setLinearVelocity(0, (float) ((Math.random() * 3) + 1) * 10);
                sRain_3.getBody().setLinearVelocity(0, (float) ((Math.random() * 3) + 1) * 10);
                sRain_4.getBody().setLinearVelocity(0, (float) ((Math.random() * 3) + 1) * 10);
                sRain_5.getBody().setLinearVelocity(0, (float) ((Math.random() * 3) + 1) * 10);
                sRain_6.getBody().setLinearVelocity(0, (float) ((Math.random() * 3) + 1) * 10);
                sRain_7.getBody().setLinearVelocity(0, (float) ((Math.random() * 3) + 1) * 10);
                sRain_8.getBody().setLinearVelocity(0, (float) ((Math.random() * 3) + 1) * 10);
            }


            private void fire1() {
                MultiplayerClient.this.mServerConnector.registerServerMessage(ServerMessages.SERVER_MESSAGE_FIRE1, Fire1ServerMessage.class,
                        new IServerMessageHandler<SocketConnection>() {

                    // If a client receives the SERVER_MESSAGE_ADD_POINT server message,
                    // Fire the following code...
                    @Override
                    public void onHandleMessage(ServerConnector<SocketConnection> pServerConnector, IServerMessage pServerMessage) throws IOException {

                        // obtain the class casted server message
                        Fire1ServerMessage message = (Fire1ServerMessage) pServerMessage;
                        fire1Helper(message.getX(), message.getY());
                    }
                });
            }


            private void fire2() {
                MultiplayerClient.this.mServerConnector.registerServerMessage(ServerMessages.SERVER_MESSAGE_FIRE2, Fire2ServerMessage.class,
                        new IServerMessageHandler<SocketConnection>() {

                    // If a client receives the SERVER_MESSAGE_ADD_POINT server message,
                    // Fire the following code...
                    @Override
                    public void onHandleMessage(ServerConnector<SocketConnection> pServerConnector, IServerMessage pServerMessage) throws IOException {

                        // obtain the class casted server message
                        Fire2ServerMessage message = (Fire2ServerMessage) pServerMessage;
                        fire2Helper(message.getX(), message.getY());
                    }
                });
            }


            private void fire1Helper(float pValueX, float pValueY) {
                if (game.sHero1.isFlippedHorizontal()) {
                    game.sHeroGun1.setRotation(MathUtils.radToDeg((float) Math.atan2(pValueX, -pValueY)) + 90);
                    analogRightServerClientHelper1(true, pValueX, pValueY);
                } else {
                    game.sHeroGun1.setRotation(MathUtils.radToDeg((float) Math.atan2(pValueX, -pValueY)) - 90);
                    analogRightServerClientHelper1(false, pValueX, pValueY);
                }
            }


            private void fire2Helper(float pValueX, float pValueY) {
                if (game.sHero2.isFlippedHorizontal()) {
                    game.sHeroGun2.setRotation(MathUtils.radToDeg((float) Math.atan2(pValueX, -pValueY)) + 90);
                    analogRightServerClientHelper2(true, pValueX, pValueY);
                } else {
                    game.sHeroGun2.setRotation(MathUtils.radToDeg((float) Math.atan2(pValueX, -pValueY)) - 90);
                    analogRightServerClientHelper2(false, pValueX, pValueY);
                }
            }


            private void analogRightServerClientHelper1(boolean isFilip, float pValueX, float pValueY) {
                if (game.canFire1) {
                    float shotX = 0;
                    float shotY = game.sHeroGun1.getY();
                    if (isFilip) {
                        shotX = game.sHeroGun1.getX() + game.sHeroGun1.getWidth() / 2;
                    } else {
                        shotX = game.sHeroGun1.getX() + game.sHeroGun1.getWidth() / 4;
                    }
                    game.shotCreat(shotX, shotY, isFilip);

                    float[] fireCoordinate;
                    if (isFilip) {
                        fireCoordinate = game.sHeroGun1.convertLocalToSceneCoordinates( -game.sHeroGun1.getWidth() / 2, -game.sHeroGun1.getHeight() / 2);
                    } else {
                        fireCoordinate = game.sHeroGun1.convertLocalToSceneCoordinates(game.sHeroGun1.getWidth() / 2, -game.sHeroGun1.getHeight() / 2);
                    }

                    GunFire sGunFire =
                            new GunFire(game, fireCoordinate[0], fireCoordinate[1], 60, 34, game.rGunFire, isFilip, pValueX, pValueY, game.getVertexBufferObjectManager());
                    game.scene.attachChild(sGunFire);

                    game.fastGunFireManager1();

                    double angle = Math.atan2(pValueY, pValueX);
                    double moveX = Math.cos(angle);
                    double moveY = Math.sin(angle);

                    try {
                        Log.i("FIRE_1", moveX + " " + moveY + " " + sGunFire.speed);
                        sGunFire.getBody().setLinearVelocity((float) (moveX * sGunFire.speed), (float) (moveY * sGunFire.speed));
                        Log.i("FIRE_1", "CRASH0");
                        if (game.mServer != null) {
                            if (game.mClient != null) {
                                game.soundGunFire.play();
                            }
                        } else if (game.mClient != null) {
                            //
                        }
                        Log.i("FIRE_1", "CRASH1");
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                game.canFire1 = false;
            }


            private void analogRightServerClientHelper2(boolean isFilip, float pValueX, float pValueY) {
                if (game.canFire2) {
                    float shotX = 0;
                    float shotY = game.sHeroGun2.getY();
                    if (isFilip) {
                        shotX = game.sHeroGun2.getX() + game.sHeroGun2.getWidth() / 2;
                    } else {
                        shotX = game.sHeroGun2.getX() + game.sHeroGun2.getWidth() / 4;
                    }
                    game.shotCreat(shotX, shotY, isFilip);

                    float[] fireCoordinate;
                    if (isFilip) {
                        fireCoordinate = game.sHeroGun2.convertLocalToSceneCoordinates( -game.sHeroGun2.getWidth() / 2, -game.sHeroGun2.getHeight() / 2);
                    } else {
                        fireCoordinate = game.sHeroGun2.convertLocalToSceneCoordinates(game.sHeroGun2.getWidth() / 2, -game.sHeroGun2.getHeight() / 2);
                    }

                    GunFire sGunFire =
                            new GunFire(game, fireCoordinate[0], fireCoordinate[1], 60, 34, game.rGunFire, isFilip, pValueX, pValueY, game.getVertexBufferObjectManager());
                    game.scene.attachChild(sGunFire);

                    game.fastGunFireManager2();

                    double angle = Math.atan2(pValueY, pValueX);
                    double moveX = Math.cos(angle);
                    double moveY = Math.sin(angle);
                    try {
                        Log.i("FIRE_2", moveX + " " + moveY + " " + sGunFire.speed);
                        sGunFire.getBody().setLinearVelocity((float) (moveX * sGunFire.speed), (float) (moveY * sGunFire.speed));
                        Log.i("FIRE_2", "CRASH0");

                        if (game.mServer != null) {
                            if (game.mClient != null) {
                                //
                            }
                        } else if (game.mClient != null) {
                            game.soundGunFire.play();
                        }
                        Log.i("FIRE_2", "CRASH1");
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                game.canFire2 = false;
            }


            private void fast() {
                MultiplayerClient.this.mServerConnector.registerServerMessage(ServerMessages.SERVER_MESSAGE_FAST, FastServerMessage.class,
                        new IServerMessageHandler<SocketConnection>() {

                    // If a client receives the SERVER_MESSAGE_ADD_POINT server message,
                    // Fire the following code...
                    @Override
                    public void onHandleMessage(ServerConnector<SocketConnection> pServerConnector, IServerMessage pServerMessage) throws IOException {

                        // obtain the class casted server message
                        FastServerMessage message = (FastServerMessage) pServerMessage;
                        if (message.getHero()) {
                            if (message.getStatus()) {
                                game.sHero1.fireTime = 0.05f;
                                game.timer1.setTimerSeconds(game.sHero1.fireTime);
                            } else {
                                game.sHero1.fireTime = (1.25f - 10 * 0.1f);
                                game.timer1.setTimerSeconds(game.sHero1.fireTime);
                            }
                        } else {
                            if (message.getStatus()) {
                                game.sHero2.fireTime = 0.05f;
                                game.timer2.setTimerSeconds(game.sHero2.fireTime);
                            } else {
                                game.sHero2.fireTime = (1.25f - 10 * 0.1f);
                                game.timer2.setTimerSeconds(game.sHero2.fireTime);
                            }
                        }
                    }
                });
            }


            private void timer() {
                MultiplayerClient.this.mServerConnector.registerServerMessage(ServerMessages.SERVER_MESSAGE_TIMER, TimerServerMessage.class,
                        new IServerMessageHandler<SocketConnection>() {

                    // If a client receives the SERVER_MESSAGE_ADD_POINT server message,
                    // Fire the following code...
                    @Override
                    public void onHandleMessage(ServerConnector<SocketConnection> pServerConnector, IServerMessage pServerMessage) throws IOException {

                        // obtain the class casted server message
                        TimerServerMessage message = (TimerServerMessage) pServerMessage;
                        Log.i("TIMER", message.getIntSpriteId() + " X : " + message.getX() + " Y : " + message.getY() + " VX : " + message.getVX() + " VY : " + message.getVY());
                        if (game.myPhysicsWorld.isLocked()) {
                            Log.e("CRASH", "LOCK_T");
                            return;
                        } else {
                            try {
                                game.sHero1.getBody().setTransform(message.getX(), message.getY(), 0);
                                game.sHero1.getBody().setLinearVelocity(message.getVX(), message.getVY());
                            }
                            catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                });
            }


            private void timer2() {
                MultiplayerClient.this.mServerConnector.registerServerMessage(ServerMessages.SERVER_MESSAGE_TIMER2, Timer2ServerMessage.class,
                        new IServerMessageHandler<SocketConnection>() {

                    // If a client receives the SERVER_MESSAGE_ADD_POINT server message,
                    // Fire the following code...
                    @Override
                    public void onHandleMessage(ServerConnector<SocketConnection> pServerConnector, IServerMessage pServerMessage) throws IOException {

                        // obtain the class casted server message
                        Timer2ServerMessage message = (Timer2ServerMessage) pServerMessage;
                        Log.i("TIMER", message.getIntSpriteId() + " X : " + message.getX() + " Y : " + message.getY() + " VX : " + message.getVX() + " VY : " + message.getVY());
                        if (game.myPhysicsWorld.isLocked()) {
                            Log.e("CRASH", "LOCK_T");
                            return;
                        } else {
                            try {
                                game.sHero2.getBody().setTransform(message.getX(), message.getY(), 0);
                                game.sHero2.getBody().setLinearVelocity(message.getVX(), message.getVY());
                            }
                            catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                    }
                });
            }


            private void moveHero1() {
                MultiplayerClient.this.mServerConnector.registerServerMessage(ServerMessages.SERVER_MESSAGE_MOVE_BOX, MoveBoxServerMessage.class,
                        new IServerMessageHandler<SocketConnection>() {

                    // If a client receives the SERVER_MESSAGE_ADD_POINT server message,
                    // Fire the following code...
                    @Override
                    public void onHandleMessage(ServerConnector<SocketConnection> pServerConnector, IServerMessage pServerMessage) throws IOException {

                        // obtain the class casted server message
                        MoveBoxServerMessage message = (MoveBoxServerMessage) pServerMessage;
                        game.sHero1.getBody().setLinearVelocity(message.getX() * 10, message.getY() * 10);
                        hero1Aimate(message.getX(), message.getY());
                    }
                });
            }


            private void moveHero2() {
                MultiplayerClient.this.mServerConnector.registerServerMessage(ServerMessages.SERVER_MESSAGE_MOVE_CIRCLE, MoveCircleServerMessage.class,
                        new IServerMessageHandler<SocketConnection>() {

                    // If a client receives the SERVER_MESSAGE_ADD_POINT server message,
                    // Fire the following code...
                    @Override
                    public void onHandleMessage(ServerConnector<SocketConnection> pServerConnector, IServerMessage pServerMessage) throws IOException {

                        // obtain the class casted server message
                        MoveCircleServerMessage message = (MoveCircleServerMessage) pServerMessage;
                        game.sHero2.getBody().setLinearVelocity(message.getX() * 10, message.getY() * 10);
                        hero2Aimate(message.getX(), message.getY());
                    }
                });
            }


            private void hero2Aimate(float pValueX, float pValueY) {
                if ((pValueX == 0 && pValueX == 0)) {
                    game.sHero2.heroStay();
                } else {
                    game.sHero2.heroRun();
                }

                if (pValueX < 0 && ( !game.sHero2.isFlippedHorizontal())) {
                    game.sHero2.setFlippedHorizontal(true);
                } else if (pValueX > 0 && game.sHero2.isFlippedHorizontal()) {
                    game.sHero2.setFlippedHorizontal(false);
                }

                if (pValueX < 0 && ( !game.sHeroGun2.isFlippedHorizontal())) {
                    game.sHeroGun2.setFlippedHorizontal(true);
                } else if (pValueX > 0 && game.sHeroGun2.isFlippedHorizontal()) {
                    game.sHeroGun2.setFlippedHorizontal(false);
                }
            }


            private void hero1Aimate(float pValueX, float pValueY) {
                if ((pValueX == 0 && pValueX == 0)) {
                    game.sHero1.heroStay();
                } else {
                    game.sHero1.heroRun();
                }

                if (pValueX < 0 && ( !game.sHero1.isFlippedHorizontal())) {
                    game.sHero1.setFlippedHorizontal(true);
                } else if (pValueX > 0 && game.sHero1.isFlippedHorizontal()) {
                    game.sHero1.setFlippedHorizontal(false);
                }

                if (pValueX < 0 && ( !game.sHeroGun1.isFlippedHorizontal())) {
                    game.sHeroGun1.setFlippedHorizontal(true);
                } else if (pValueX > 0 && game.sHeroGun1.isFlippedHorizontal()) {
                    game.sHeroGun1.setFlippedHorizontal(false);
                }
            }
        });
    }


    // Set the client's point color
    public void setDrawColor(final int pColorId) {
        this.mColorId = pColorId;
    }


    // Obtain color Id
    public int getDrawColor() {
        return this.mColorId;
    }


    // Send a client message through the server connector,
    // passing the message to the server
    public void sendMessage(ClientMessage pClientMessage) {
        try {
            this.mServerConnector.sendClientMessage(pClientMessage);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }


    // Terminate method, used to terminate both the client's connection
    // to the server as well as the client thread
    public void terminate() {
        if (this.mServerConnector != null)
            this.mServerConnector.terminate();
    }


    // Listener - states when we (as a client) have connected to a server
    @Override
    public void onStarted(ServerConnector<SocketConnection> pServerConnector) {
        Log.i(TAG, "Connected :" + pServerConnector.getConnection().getSocket().getInetAddress().getHostAddress().toString());
        if ( !pServerConnector.getConnection().getSocket().getInetAddress().getHostAddress().toString().equals("127.0.0.1")) {
            MultiPlayerGame.getInstance().sendClientMsgToServer();
        }
    }


    // Listener - states when we (as a client) have disconnected from a server
    @Override
    public void onTerminated(ServerConnector<SocketConnection> pServerConnector) {
        //  Log.i(TAG, "Disonnected :" + pServerConnector.getConnection().getSocket().getInetAddress().getHostAddress().toString());
    }
}