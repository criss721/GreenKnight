package com.freestyler.greenknight.multiplayer;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Random;
import javax.microedition.khronos.opengles.GL10;
import org.andengine.audio.music.Music;
import org.andengine.audio.music.MusicFactory;
import org.andengine.audio.sound.Sound;
import org.andengine.audio.sound.SoundFactory;
import org.andengine.engine.Engine;
import org.andengine.engine.LimitedFPSEngine;
import org.andengine.engine.camera.BoundCamera;
import org.andengine.engine.camera.hud.HUD;
import org.andengine.engine.camera.hud.controls.AnalogOnScreenControl;
import org.andengine.engine.camera.hud.controls.AnalogOnScreenControl.IAnalogOnScreenControlListener;
import org.andengine.engine.camera.hud.controls.BaseOnScreenControl;
import org.andengine.engine.handler.timer.ITimerCallback;
import org.andengine.engine.handler.timer.TimerHandler;
import org.andengine.engine.options.EngineOptions;
import org.andengine.engine.options.ScreenOrientation;
import org.andengine.engine.options.resolutionpolicy.RatioResolutionPolicy;
import org.andengine.entity.IEntity;
import org.andengine.entity.modifier.AlphaModifier;
import org.andengine.entity.modifier.DelayModifier;
import org.andengine.entity.modifier.IEntityModifier.IEntityModifierListener;
import org.andengine.entity.modifier.LoopEntityModifier;
import org.andengine.entity.modifier.MoveXModifier;
import org.andengine.entity.modifier.MoveYModifier;
import org.andengine.entity.modifier.PathModifier;
import org.andengine.entity.modifier.PathModifier.Path;
import org.andengine.entity.modifier.RotationModifier;
import org.andengine.entity.modifier.SequenceEntityModifier;
import org.andengine.entity.primitive.Line;
import org.andengine.entity.primitive.Rectangle;
import org.andengine.entity.scene.Scene;
import org.andengine.entity.scene.menu.MenuScene;
import org.andengine.entity.scene.menu.MenuScene.IOnMenuItemClickListener;
import org.andengine.entity.scene.menu.item.AnimatedSpriteMenuItem;
import org.andengine.entity.scene.menu.item.IMenuItem;
import org.andengine.entity.scene.menu.item.SpriteMenuItem;
import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.entity.sprite.AnimatedSprite.IAnimationListener;
import org.andengine.entity.sprite.Sprite;
import org.andengine.entity.text.Text;
import org.andengine.entity.util.ScreenCapture;
import org.andengine.entity.util.ScreenCapture.IScreenCaptureCallback;
import org.andengine.extension.multiplayer.protocol.adt.message.IMessage;
import org.andengine.extension.multiplayer.protocol.util.MessagePool;
import org.andengine.extension.physics.box2d.FixedStepPhysicsWorld;
import org.andengine.extension.physics.box2d.PhysicsFactory;
import org.andengine.extension.tmx.TMXLayer;
import org.andengine.extension.tmx.TMXLoader;
import org.andengine.extension.tmx.TMXLoader.ITMXTilePropertiesListener;
import org.andengine.extension.tmx.TMXProperties;
import org.andengine.extension.tmx.TMXTile;
import org.andengine.extension.tmx.TMXTileProperty;
import org.andengine.extension.tmx.TMXTiledMap;
import org.andengine.extension.tmx.util.exception.TMXLoadException;
import org.andengine.input.touch.TouchEvent;
import org.andengine.opengl.font.StrokeFont;
import org.andengine.opengl.texture.ITexture;
import org.andengine.opengl.texture.TextureOptions;
import org.andengine.opengl.texture.atlas.bitmap.BitmapTextureAtlas;
import org.andengine.opengl.texture.atlas.bitmap.BitmapTextureAtlasTextureRegionFactory;
import org.andengine.opengl.texture.atlas.bitmap.BuildableBitmapTextureAtlas;
import org.andengine.opengl.texture.atlas.bitmap.source.IBitmapTextureAtlasSource;
import org.andengine.opengl.texture.atlas.buildable.builder.BlackPawnTextureAtlasBuilder;
import org.andengine.opengl.texture.atlas.buildable.builder.ITextureAtlasBuilder.TextureAtlasBuilderException;
import org.andengine.opengl.texture.region.ITextureRegion;
import org.andengine.opengl.texture.region.TiledTextureRegion;
import org.andengine.opengl.vbo.VertexBufferObjectManager;
import org.andengine.ui.activity.BaseGameActivity;
import org.andengine.util.IDisposable.AlreadyDisposedException;
import org.andengine.util.SAXUtils;
import org.andengine.util.color.Color;
import org.andengine.util.debug.Debug;
import org.andengine.util.level.IEntityLoader;
import org.andengine.util.level.LevelLoader;
import org.andengine.util.level.constants.LevelConstants;
import org.andengine.util.modifier.IModifier;
import org.andengine.util.modifier.IModifier.IModifierListener;
import org.andengine.util.modifier.ease.EaseBounceOut;
import org.json.JSONArray;
import org.json.JSONObject;
import org.xml.sax.Attributes;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.freestyler.greenknight.criss.ContactListenerManager;
import com.freestyler.greenknight.criss.G;
import com.freestyler.greenknight.criss.PrefSecure;
import com.freestyler.greenknight.criss.R;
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
import com.freestyler.greenknight.multiplayer.enemy.Bat_E;
import com.freestyler.greenknight.multiplayer.enemy.Bg_E;
import com.freestyler.greenknight.multiplayer.enemy.Bomb;
import com.freestyler.greenknight.multiplayer.enemy.Gobline_E;
import com.freestyler.greenknight.multiplayer.enemy.Lg_E;
import com.freestyler.greenknight.multiplayer.enemy.Rogue;
import com.freestyler.greenknight.multiplayer.enemy.Skull_E;
import com.freestyler.greenknight.multiplayer.enemy.Wurm;
import com.freestyler.greenknight.multiplayer.serverMessages.AddSpriteServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.FastServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Fire1ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Fire2ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.LevelServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.MoveBoxServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.MoveCircleServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.MoveSpriteServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.RemoveSpriteServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.ServerMessages;
import com.freestyler.greenknight.multiplayer.serverMessages.Spell1ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Spell2ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.Timer2ServerMessage;
import com.freestyler.greenknight.multiplayer.serverMessages.TimerServerMessage;
import com.google.analytics.tracking.android.EasyTracker;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.content.DialogInterface.OnDismissListener;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Paint.Align;
import android.graphics.Paint.Style;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;


/**
 * @author Javad
 * Jan 22, 2017 4:49:30 PM
 */
public class MultiPlayerGame extends BaseGameActivity implements IOnMenuItemClickListener {

    public static final int             WIDTH                        = 800;
    public static final int             HEIGHT                       = 480;
    public static final int[]           MAP_AREA                     = new int[2];
    public Scene                        scene;
    public BoundCamera                  camera;
    public HUD                          HUD                          = new HUD();
    private TMXTiledMap                 mTMXTiledMap;
    public FixedStepPhysicsWorld        myPhysicsWorld;

    public FixtureDef                   COIN_FIXTURE_DEF, HERO_FIXTURE_DEF, WALL_FIXTURE_DEF, FIRE_FIXTURE_DEF, ENEMY_FIXTURE_DEF, ENEMY_FLY_FIXTURE_DEF, FIRE_E_FIXTURE_DEF, SPELL_FIXTURE_DEF;

    // Get X And Y To set Where Enemy Must Create
    final ArrayList<Float>              enemyX                       = new ArrayList<Float>();
    final ArrayList<Float>              enemyY                       = new ArrayList<Float>();

    public boolean                      canFire1                     = true;
    public boolean                      canFire2                     = true;
    public TimerHandler                 timer1;
    public TimerHandler                 timer2;

    private AnalogOnScreenControl       analogLeft, analogRight;
    private ITextureRegion              rAnalogBase, rAnalogKnob;

    public TiledTextureRegion           rCoin, rCure, rHp, rShotSwitcher, rSpell, rSpellIce, rSpellFire, rSpellRain, rSpellIce_c, rSpellFire_c, rSpellRain_c, rHero, rFireContact, rblood, rHealth,
                                                rLg_E,
                                                rBg_E, rSkull_E, rBat_E, rGobline_E, rWurm_E, rBomb, rRouge;
    public ITextureRegion               rLife_Line, rCoinCount, rCoinFree, rKillCount, rHeroGun, rGunFire, rShot, rSkullGun, rGunFire_E, rGoblineGun, rBurn, rRougeGun, rPause;

    ///----------------Not Clear !
    private TiledTextureRegion          rDialogButton, rDialogHeader;
    private ITextureRegion              rDialogMain, rDialogOver, rDialogVictory, rDialogResult, rDialogCamera, rDialogShine;
    public int                          levelLoad                    = 0;
    public int                          mustKill;
    public int                          money, gotHit1, gotHit2;
    public int[]                        arrayEnemyCounter;
    private TimerHandler                time_Lg, time_Bg, time_Skull, time_Bat, time_Gobline, time_Wurm, time_Bomb, time_Rogue;
    ///----------------Not Clear !
    public Sprite                       sHeroGun1, sHeroGun2, sLife_Line, sCoinCount, sKillCount;
    public Hero1                        sHero1;
    public Hero2                        sHero2;

    public SharedPreferences.Editor     editor;

    private StrokeFont                  fontMony, fontKill;

    public long                         startTime, elapsedTime = 0;
    private boolean                     canElapse, canStart = true;

    private Music                       musicGame;
    public Sound                        soundCoin, soundCure, soundGunFire, soundSpellIce, soundSpellFire, soundSpellRain, soundHeroHit, soundHeroDie, soundVictory, soundSpellReady, soundCamera,
                                                soundGunSwitch;
    public ArrayList<Sound>             arrayEnemyGunFire            = new ArrayList<Sound>();
    public ArrayList<Sound>             arrayEnemyHit                = new ArrayList<Sound>();

    public float[]                      attackTimer                  = new float[8];

    //----------------------------------
    // Server & client id's
    private static final int            SERVER_ID                    = 0;
    private static final int            CLIENT_ID                    = 1;
    // Loopback IP (Localhost)
    private static final String         LOCALHOST_IP                 = "127.0.0.1";
    // Server connection port
    private static final int            SERVER_PORT                  = 4444;
    // Dialog constants
    private static final int            DIALOG_CHOOSE_ENVIRONMENT_ID = 0;
    private static final int            DIALOG_ENTER_SERVER_IP       = DIALOG_CHOOSE_ENVIRONMENT_ID + 1;
    // Client object
    public MultiplayerClient            mClient;
    // Server object
    public MultiplayerServer            mServer;
    // The server IP is localhost by default, unless a device chooses client-mode
    private String                      mServerIP                    = LOCALHOST_IP;
    // We should obtain a message pool in order to recycle old messages
    private final MessagePool<IMessage> mMessagePool                 = new MessagePool<IMessage>();

    private static MultiPlayerGame      game;
    private boolean                     isServerChoose               = false;


    public static MultiPlayerGame getInstance() {
        return game;
    }


    @Override
    public Engine onCreateEngine(EngineOptions pEngineOptions) {
        return new LimitedFPSEngine(pEngineOptions, 60);
    }


    @Override
    public EngineOptions onCreateEngineOptions() {
        camera = new BoundCamera(0, 0, WIDTH, HEIGHT);
        EngineOptions engineOptions = new EngineOptions(true, ScreenOrientation.LANDSCAPE_FIXED, new RatioResolutionPolicy(WIDTH, HEIGHT), camera);
        engineOptions.getTouchOptions().setNeedsMultiTouch(true);
        engineOptions.getAudioOptions().setNeedsMusic(true);
        engineOptions.getAudioOptions().setNeedsSound(true);

        registerMessages();

        // Display the dialog which prompts the device to select either server,
        // client, or both
        return engineOptions;
    }


    private void registerMessages() {
        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_ADD_SPRITE, AddSpriteServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_ADD_SPRITE, AddSpriteClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_REMOVE_SPRITE, RemoveSpriteServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_REMOVE_SPRITE, RemoveSpriteClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_MOVE_SPRITE, MoveSpriteServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_MOVE_SPRITE, MoveSpriteClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_MOVE_CIRCLE, MoveCircleServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_MOVE_CIRCLE, MoveCircleClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_MOVE_BOX, MoveBoxServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_MOVE_BOX, MoveBoxClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_TIMER, TimerServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_TIMER, TimerClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_TIMER2, Timer2ServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_TIMER2, Timer2ClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_FAST, FastServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_FAST, FastClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_FIRE1, Fire1ServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_FIRE1, Fire1ClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_FIRE2, Fire2ServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_FIRE2, Fire2ClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_SPELL1, Spell1ServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_SPELL1, Spell1ClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_SPELL2, Spell2ServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_SPELL2, Spell2ClientMessage.class);

        this.mMessagePool.registerMessage(ServerMessages.SERVER_MESSAGE_MSG, LevelServerMessage.class);
        this.mMessagePool.registerMessage(ClientMessages.CLIENT_MESSAGE_MSG, LevelClientMessage.class);
    }


    @Override
    public void onCreateResources(OnCreateResourcesCallback pOnCreateResourcesCallback) throws Exception {
        BitmapTextureAtlasTextureRegionFactory.setAssetBasePath("gfx/");

        BuildableBitmapTextureAtlas atlas = new BuildableBitmapTextureAtlas(getTextureManager(), 1024, 1024);
        rHero = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "game/hero.png", 8, 8); //66*68
        rHeroGun = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "game/gun_1.png"); //66*24
        rGunFire = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "game/gun_fire.png"); //66*24
        rFireContact = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "game/fire_contact.png", 2, 1); //132*83
        rShot = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "game/shot.png"); //66*24
        rLg_E = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "enemy/lg_e.png", 3, 3); //132*83
        rHealth = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "hud/health.png", 6, 5); //66*24
        rLife_Line = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "hud/life_line.png"); //66*24
        rBg_E = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "enemy/bg_e.png", 5, 4); //400*224
        rSkull_E = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "enemy/skull.png", 4, 4); //216*224
        rSkullGun = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "enemy/skull_gun.png"); //47*17
        rGunFire_E = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "enemy/gunfire_e.png"); //56*51
        rCoinCount = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "hud/coin_count.png"); //143*46
        rCoin = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "game/coin.png", 3, 3); //96*90
        rCure = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "game/cure.png", 3, 3); //78*102
        rHp = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "hud/hp.png", 3, 2); //198*64
        rKillCount = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "hud/kill.png"); //36*34
        rShotSwitcher = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "hud/shot_switch.png", 2, 1); //96*48
        rCoinFree = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "hud/coin_free.png"); //117*72
        rSpell = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "hud/spells.png", 3, 3); //186*186
        rSpellIce = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "game/spell_ice.png", 1, 1); //67*31
        rSpellIce_c = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "game/spell_ice_c.png", 3, 2); //252*144
        rSpellFire = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "game/spell_fire.png", 2, 2); //168*76
        rSpellRain = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "game/spell_rain.png", 2, 2); //168*76
        rBat_E = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "enemy/bat_e.png", 4, 3); //168*76
        rAnalogBase = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "game/onscreen_control_base.png"); //36*34
        rAnalogKnob = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "game/onscreen_control_knob.png"); //36*34
        rGoblineGun = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "enemy/gobline_gun.png"); //47*17
        rBurn = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "game/burn.png"); //47*17
        rRougeGun = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "enemy/rogue_gun.png"); //47*17
        rPause = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "hud/pause.png"); //47*17
        rBomb = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "enemy/bomb.png", 3, 3); //154*248
        rDialogButton = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "dialog/buttom.png", 2, 1); //47*17
        rDialogOver = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "dialog/over.png"); //47*17
        rDialogVictory = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "dialog/victory.png"); //47*17
        rDialogCamera = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "dialog/camera.png"); //47*17
        rDialogShine = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "dialog/shine.png"); //47*17

        BitmapTextureAtlas atlasSpell = new BitmapTextureAtlas(this.getTextureManager(), 1024, 1024, TextureOptions.BILINEAR);
        rSpellRain_c = new BitmapTextureAtlasTextureRegionFactory().createTiledFromAsset(atlasSpell, this, "game/spell_rain_c.png", 0, 0, 5, 5); //500*800
        rSpellFire_c = new BitmapTextureAtlasTextureRegionFactory().createTiledFromAsset(atlasSpell, this, "game/spell_fire_c.png", 500, 0, 5, 5); //500*675

        BuildableBitmapTextureAtlas atlas_2 = new BuildableBitmapTextureAtlas(getTextureManager(), 1024, 1024);
        rblood = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas_2, this, "enemy/blood.png", 1, 4); //154*248
        rGobline_E = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas_2, this, "enemy/gobline.png", 4, 4); //154*248
        rWurm_E = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas_2, this, "enemy/wurm.png", 6, 6); //154*248
        rRouge = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas_2, this, "enemy/rogue.png", 4, 4); //154*248
        rDialogMain = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas_2, this, "dialog/main.png"); //47*17
        rDialogHeader = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas_2, this, "dialog/header.png", 1, 3); //47*17
        rDialogResult = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas_2, this, "dialog/result.png"); //47*17

        try {
            atlas.build(new BlackPawnTextureAtlasBuilder<IBitmapTextureAtlasSource, BitmapTextureAtlas>(0, 1, 1));
            atlas_2.build(new BlackPawnTextureAtlasBuilder<IBitmapTextureAtlasSource, BitmapTextureAtlas>(0, 1, 1));
        }
        catch (TextureAtlasBuilderException e) {
            e.printStackTrace();
        }

        final ITexture strokeFontTexture = new BitmapTextureAtlas(this.getTextureManager(), 128, 56, TextureOptions.BILINEAR);
        final ITexture strokeFontTexture2 = new BitmapTextureAtlas(this.getTextureManager(), 128, 62, TextureOptions.BILINEAR);

        fontKill = new StrokeFont(this.getFontManager(), strokeFontTexture, Typeface.create(Typeface.DEFAULT, Typeface.BOLD), 28, true, Color.WHITE, 2, Color.BLACK);
        fontMony = new StrokeFont(this.getFontManager(), strokeFontTexture2, Typeface.create(Typeface.DEFAULT, Typeface.BOLD), 32, true, Color.WHITE, 2, Color.BLACK);

        fontMony.load();
        fontKill.load();

        atlas.load();
        atlas_2.load();
        atlasSpell.load();

        MusicFactory.setAssetBasePath("sfx/");
        SoundFactory.setAssetBasePath("sfx/");
        try {
            musicGame = MusicFactory.createMusicFromAsset(getMusicManager(), this, "game/game.mp3");
            musicGame.setLooping(true);
            musicGame.setVolume(0.5f);
        }
        catch (Exception e) {}

        // Load Sound
        try {
            soundCoin = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/coin.mp3");
            soundCure = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/cure.mp3");
            soundGunFire = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/herogunfire.mp3");
            soundGunFire.setVolume(0.33f);
            soundSpellIce = SoundFactory.createSoundFromAsset(getSoundManager(), this, "spell/spellice.mp3");
            soundHeroHit = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/herohit.mp3");
            soundSpellFire = SoundFactory.createSoundFromAsset(getSoundManager(), this, "spell/spellfire.mp3");
            soundSpellRain = SoundFactory.createSoundFromAsset(getSoundManager(), this, "spell/spellrain.mp3");
            soundHeroDie = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/herodie.mp3");
            arrayEnemyGunFire.add(SoundFactory.createSoundFromAsset(getSoundManager(), this, "enemy/enemygunfire_0.mp3"));
            arrayEnemyGunFire.add(SoundFactory.createSoundFromAsset(getSoundManager(), this, "enemy/enemygunfire_1.mp3"));
            arrayEnemyGunFire.add(SoundFactory.createSoundFromAsset(getSoundManager(), this, "enemy/enemygunfire_2.mp3"));
            arrayEnemyHit.add(SoundFactory.createSoundFromAsset(getSoundManager(), this, "enemy/enemyhit_0.mp3"));
            arrayEnemyHit.add(SoundFactory.createSoundFromAsset(getSoundManager(), this, "enemy/enemyhit_1.mp3"));
            arrayEnemyHit.add(SoundFactory.createSoundFromAsset(getSoundManager(), this, "enemy/enemyhit_2.mp3"));
            arrayEnemyHit.add(SoundFactory.createSoundFromAsset(getSoundManager(), this, "enemy/enemyhit_3.mp3"));
            soundVictory = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/victory.mp3");
            soundSpellReady = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/spell_ready.mp3");
            soundCamera = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/camera.mp3");
            soundGunSwitch = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/gunswitch.mp3");

            for (Sound enemyFire: arrayEnemyGunFire) {
                enemyFire.setVolume(0.5f);
            }
            for (Sound enemyHit: arrayEnemyHit) {
                enemyHit.setVolume(0.5f);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        pOnCreateResourcesCallback.onCreateResourcesFinished();
    }


    @Override
    public synchronized void onPauseGame() {
        if (musicGame != null && musicGame.isPlaying()) {
            musicGame.pause();
        }
        super.onPauseGame();
    }


    @Override
    public synchronized void onResumeGame() {
        if (musicGame != null && !musicGame.isPlaying() && canStart) {
            musicGame.play();
        }
        super.onResumeGame();
        hideNavigation();
    }


    @Override
    protected void onDestroy() {
        //.    ReduceItems.reduce(BaseActivityGame.this);

        // Terminate the client and server socket connections
        // when the application is destroyed
        if (this.mClient != null) {
            this.mClient.terminate();
        }

        if (this.mServer != null) {
            this.mServer.terminate();
        }

        super.onDestroy();
    }


    @Override
    protected void onCreate(Bundle pSavedInstanceState) {
        super.onCreate(pSavedInstanceState);
        editor = G.preferences.edit();
        game = MultiPlayerGame.this;

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            levelLoad = extras.getInt("LEVEL");
            arrayEnemyCounter = extras.getIntArray("ENEMY");
            mustKill = extras.getInt("KILL");
            attackTimer = extras.getFloatArray("TIMER");
            dialogServerIp(extras.getString("IP"));
            isServerChoose = true;
        } else {
            Log.e("EXTRAS", "extras = null");
            isServerChoose = false;
        }
        // need get Map
    }


    @Override
    public void onCreateScene(OnCreateSceneCallback pOnCreateSceneCallback) throws Exception {
        // mEngine.registerUpdateHandler(new FPSLogger());
        scene = new Scene();
        myPhysicsWorld = new FixedStepPhysicsWorld(60, new Vector2(0f, 0f), true, 8, 3);
        scene.registerUpdateHandler(myPhysicsWorld);
        /*
        bodyFilterBuilder();
        
        //> makeLevel();
        
        heroAndGun();
        HUDBuilder();
        analogLeft();
        analogRight();
        //> canFireDelay(); // Determine in 1 Second How Much can fire Shooting
        HUDManager(10, (Integer) sCoinCount.getUserData(), ((Integer) sKillCount.getUserData())); // Need Dont Pref
        */
        //> makeEnemyAttack(); //Need Attack To Random Hero

        if (isServerChoose) {
            G.HANDLER.postDelayed(new Runnable() {

                @Override
                public void run() {
                    initServerAndClient();
                    makeLevel();
                    camera.setChaseEntity(sHero1);
                    timer();
                    canFireDelay();
                }
            }, 1000);
        } else {
            Log.i("SERVER_1", "" + isServerChoose);
            G.HANDLER.post(new Runnable() {

                @Override
                public void run() {
                    Log.i("SERVER_2", "" + isServerChoose);
                    MultiPlayerGame.this.showDialog(DIALOG_ENTER_SERVER_IP);
                }

            });
        }
        /*
        G.HANDLER.post(new Runnable() {
        
        @Override
        public void run() {
            Log.i("SERVER_2", "" + isServerChoose);
            MultiPlayerGame.this.showDialog(DIALOG_CHOOSE_ENVIRONMENT_ID);
        }
        });
        */
        pOnCreateSceneCallback.onCreateSceneFinished(scene);
    }


    public void makeLevel() {
        bodyFilterBuilder();

        wallStaticBodyAndGameLevel("" + levelLoad);
        camera.setBounds(0, 0, MAP_AREA[0], MAP_AREA[1]);
        camera.setBoundsEnabled(true);

        heroAndGun();
        HUDBuilder();
        analogLeft();
        analogRight();
        //> canFireDelay(); // Determine in 1 Second How Much can fire Shooting
        HUDManager(10, (Integer) sCoinCount.getUserData(), ((Integer) sKillCount.getUserData())); // Need Dont Pref
    }


    public void sendClientMsgToServer() {
        if (mServer != null) {
            if (mClient != null) {
                //
            }
        } else if (mClient != null) {
            LevelClientMessage message = (LevelClientMessage) mMessagePool.obtainMessage(ClientMessages.CLIENT_MESSAGE_MSG);
            message.set("");
            mClient.sendMessage(message);
            mMessagePool.recycleMessage(message);
            Log.i("MSG", "MSG SEND");
        }
    }


    public void manageClientLevelData(String data) {
        Log.d("MSG", data);
        try {
            JSONObject json = new JSONObject(data);
            levelLoad = json.getInt("level");
            mustKill = json.getInt("kill");
            JSONArray arrayEnemy = json.getJSONArray("enemy");
            JSONArray arrayTimer = json.getJSONArray("timer");

            G.toast("برای پیروزی باید " + mustKill + " دشمن رو نابود کرد", true);

            int[] enemyArray = new int[arrayEnemy.length()];
            float[] timerArray = new float[arrayEnemy.length()];
            for (int i = 0; i < arrayEnemy.length(); i++) {
                enemyArray[i] = arrayEnemy.getInt(i);
                timerArray[i] = arrayTimer.getInt(i);
            }

            arrayEnemyCounter = enemyArray;
            attackTimer = timerArray;

            makeLevel();
            canFireDelay();
            camera.setChaseEntity(sHero2);
            timer2();
            makeEnemyAttack();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void makeEnemyAttack() {
        time_Lg = new TimerHandler(attackTimer[0], true, new ITimerCallback() { // Create Enemy : lg = Little Green

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                if (arrayEnemyCounter[0] > 0) {
                    for (int i = 0; i < enemyX.size(); i++) {
                        enemy_lg(enemyX.get(i), enemyY.get(i));
                    }
                } else {
                    scene.unregisterUpdateHandler(time_Lg);
                }
                arrayEnemyCounter[0] = arrayEnemyCounter[0] - 1;
            }
        });
        scene.registerUpdateHandler(time_Lg);
        time_Bg = new TimerHandler(attackTimer[1], true, new ITimerCallback() { // Create Enemy : bg = Big Green

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                if (arrayEnemyCounter[1] > 0) {
                    for (int i = 0; i < enemyX.size(); i++) {
                        enemy_bg(enemyX.get(i), enemyY.get(i));
                    }
                } else {
                    scene.unregisterUpdateHandler(time_Bg);
                }
                arrayEnemyCounter[1] = arrayEnemyCounter[1] - 1;
            }
        });
        scene.registerUpdateHandler(time_Bg);
        time_Skull = new TimerHandler(attackTimer[2], true, new ITimerCallback() { // Create skull Enemy

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                if (arrayEnemyCounter[2] > 0) {
                    for (int i = 0; i < enemyX.size(); i++) {
                        enemy_skull(enemyX.get(i), enemyY.get(i));
                    }
                } else {
                    scene.unregisterUpdateHandler(time_Skull);
                }
                arrayEnemyCounter[2] = arrayEnemyCounter[2] - 1;
            }
        });
        scene.registerUpdateHandler(time_Skull);
        time_Bat = new TimerHandler(attackTimer[3], true, new ITimerCallback() { // Create Bat Enemy

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                if (arrayEnemyCounter[3] > 0) {
                    for (int i = 0; i < enemyX.size(); i++) {
                        enemy_bat(enemyX.get(i), enemyY.get(i));
                    }
                } else {
                    scene.unregisterUpdateHandler(time_Bat);
                }
                arrayEnemyCounter[3] = arrayEnemyCounter[3] - 1;
            }
        });
        scene.registerUpdateHandler(time_Bat);
        time_Gobline = new TimerHandler(attackTimer[4], true, new ITimerCallback() { // Create Gobline Enemy

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                if (arrayEnemyCounter[4] > 0) {
                    for (int i = 0; i < enemyX.size(); i++) {
                        enemy_gobline(enemyX.get(i), enemyY.get(i));
                    }
                } else {
                    scene.unregisterUpdateHandler(time_Gobline);
                }
                arrayEnemyCounter[4] = arrayEnemyCounter[4] - 1;
            }
        });
        scene.registerUpdateHandler(time_Gobline);
        time_Wurm = new TimerHandler(attackTimer[5], true, new ITimerCallback() { // Create Wurm Enemy

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                if (arrayEnemyCounter[5] > 0) {
                    for (int i = 0; i < enemyX.size(); i++) {
                        enemy_wurm();
                    }
                } else {
                    scene.unregisterUpdateHandler(time_Wurm);
                }
                arrayEnemyCounter[5] = arrayEnemyCounter[5] - 1;
            }
        });
        scene.registerUpdateHandler(time_Wurm);
        time_Bomb = new TimerHandler(attackTimer[6], true, new ITimerCallback() { // Create Bomb Enemy

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                if (arrayEnemyCounter[6] > 0) {
                    for (int i = 0; i < enemyX.size(); i++) {
                        enemy_bomb(enemyX.get(i), enemyY.get(i));
                    }
                } else {
                    scene.unregisterUpdateHandler(time_Bomb);
                }
                arrayEnemyCounter[6] = arrayEnemyCounter[6] - 1;
            }
        });
        scene.registerUpdateHandler(time_Bomb);
        time_Rogue = new TimerHandler(attackTimer[7], true, new ITimerCallback() { // Create Rogue Enemy

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                if (arrayEnemyCounter[7] > 0) {
                    for (int i = 0; i < enemyX.size(); i++) {
                        enemy_rogue(enemyX.get(i), enemyY.get(i));
                    }
                } else {
                    scene.unregisterUpdateHandler(time_Rogue);
                }
                arrayEnemyCounter[7] = arrayEnemyCounter[7] - 1;
            }
        });
        scene.registerUpdateHandler(time_Rogue);
    }


    public void coinCreate(float x, float y) {
        Coin sCoin = new Coin(MultiPlayerGame.this, x, y, rCoin, getVertexBufferObjectManager());
        scene.attachChild(sCoin);
    }


    public void cureCreate(float x, float y) {
        Cure sCure = new Cure(MultiPlayerGame.this, x, y, rCure, getVertexBufferObjectManager());
        scene.attachChild(sCure);
    }


    public void enemy_lg(float x, float y) {
        Lg_E sLg_E = new Lg_E(MultiPlayerGame.this, x, y, rLg_E, getVertexBufferObjectManager());
        scene.attachChild(sLg_E);
    }


    private void enemy_bg(float x, float y) {
        Bg_E sBg_E = new Bg_E(MultiPlayerGame.this, x, y, rBg_E, getVertexBufferObjectManager());
        scene.attachChild(sBg_E);
    }


    private void enemy_skull(float x, float y) {
        Skull_E sSkull_E = new Skull_E(MultiPlayerGame.this, x, y, rSkull_E, getVertexBufferObjectManager());
        scene.attachChild(sSkull_E);
    }


    private void enemy_bat(float x, float y) {
        Bat_E sBat_E = new Bat_E(MultiPlayerGame.this, x, y, rBat_E, getVertexBufferObjectManager());
        scene.attachChild(sBat_E);
    }


    private void enemy_gobline(float x, float y) {
        Gobline_E sGobline_E = new Gobline_E(MultiPlayerGame.this, x, y, rGobline_E, getVertexBufferObjectManager());
        scene.attachChild(sGobline_E);
    }


    private void enemy_wurm() {
        float x = ((int) (Math.random() * (MAP_AREA[0] / 64))) * 64;
        float y = ((int) (Math.random() * (MAP_AREA[1] / 64))) * 64;
        Wurm sWurm_E = new Wurm(MultiPlayerGame.this, x, y, rWurm_E, getVertexBufferObjectManager());
        scene.attachChild(sWurm_E);
    }


    private void enemy_bomb(float x, float y) {
        Bomb sBomb_E = new Bomb(MultiPlayerGame.this, x, y, rBomb, getVertexBufferObjectManager());
        scene.attachChild(sBomb_E);
    }


    private void enemy_rogue(float x, float y) {
        Rogue sRogue = new Rogue(MultiPlayerGame.this, x, y, rRouge, getVertexBufferObjectManager());
        scene.attachChild(sRogue);
    }


    @Override
    public void onPopulateScene(Scene pScene, OnPopulateSceneCallback pOnPopulateSceneCallback) throws Exception {
        myPhysicsWorld.setContactListener(new ContactListener() {

            ContactListenerManager contactManager = new ContactListenerManager();


            @Override
            public void beginContact(Contact contact) {
                contactManager.contactManagment(contact.getFixtureA().getBody(), contact.getFixtureB().getBody());
            }


            @Override
            public void endContact(Contact contact) {}


            @Override
            public void preSolve(Contact contact, Manifold oldManifold) {}


            @Override
            public void postSolve(Contact contact, ContactImpulse impulse) {}

        });
        pOnPopulateSceneCallback.onPopulateSceneFinished();
    }


    /**
     * Determine in 1 Second How Much Hero can fire Shooting
     */
    public void canFireDelay() {
        if (timer1 == null) {
            timer1 = new TimerHandler(sHero1.fireTime, true, new ITimerCallback() {

                @Override
                public void onTimePassed(TimerHandler pTimerHandler) {
                    canFire1 = true;
                }
            });
            scene.registerUpdateHandler(timer1);
        }

        if (timer2 == null) {
            timer2 = new TimerHandler(sHero2.fireTime, true, new ITimerCallback() {

                @Override
                public void onTimePassed(TimerHandler pTimerHandler) {
                    canFire2 = true;
                }

            });
            scene.registerUpdateHandler(timer2);
        }
    }


    public void bloodCreate(float x, float y) {
        final AnimatedSprite blood = new AnimatedSprite(x, y, rblood, getVertexBufferObjectManager());
        blood.stopAnimation((int) (Math.random() * 4));
        blood.setZIndex(0);
        scene.attachChild(blood);
        blood.registerEntityModifier(new DelayModifier(9.0f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                mEngine.runOnUpdateThread(new Runnable() {

                    @Override
                    public void run() {
                        scene.detachChild(blood);
                        try {
                            blood.dispose();
                        }
                        catch (AlreadyDisposedException e) {}
                        System.gc();
                    }
                });
            }
        }));
    }


    private void analogRight() { // To Create GunFire And Kill Enemy :D
        analogRight = null;
        analogRight = new AnalogOnScreenControl(WIDTH - (rAnalogBase.getWidth() * 1.75f), HEIGHT - (rAnalogBase.getHeight() + rAnalogBase.getHeight() / 2), camera, rAnalogBase,
                rAnalogKnob, 0.1f, 200,
                this.getVertexBufferObjectManager(),
                new IAnalogOnScreenControlListener() {

                    @Override
                    public void onControlChange(final BaseOnScreenControl pBaseOnScreenControl, final float pValueX, final float pValueY) {
                        if (pValueX == 0 && pValueY == 0) {
                            // NoThing
                        } else {
                            analogRightHelper(pValueX, pValueY);
                        }
                    }


                    @Override
                    public void onControlClick(final AnalogOnScreenControl pAnalogOnScreenControl) {
                        // NoThing
                    }
                });
        analogRight.getControlBase().setBlendFunction(GL10.GL_SRC_ALPHA, GL10.GL_ONE_MINUS_SRC_ALPHA);
        analogRight.getControlBase().setScaleCenter(0, 128);
        analogRight.getControlBase().setScale(1.25f);
        analogRight.getControlKnob().setScale(1.25f);
        analogRight.getControlBase().setAlpha(0.1f);
        analogRight.getControlKnob().setAlpha(0.1f);
        analogRight.refreshControlKnobPosition();

        analogLeft.setChildScene(analogRight);
    }


    /*
     * After Each Shooting canFire Must be False Case Always canFileDelay() Change it to True ,these We Can Limited GunFire Per Secound
     * After Any Shooting We Must Show Bullet Falling Down < (This Need More Than One Animation And Will Be Change It Future)
     * At The End We Crate A Bullet << Three Primitive (Boolean,float,float) Determine Position Of Bullet Must Be front Of Gun (Have A Little Issue , Can fixed in Future)
     */
    private void analogRightHelper(float pValueX, float pValueY) {
        if (mServer != null) {
            if (mClient != null) {
                if (sHero1.life > 0) {
                    Fire1ServerMessage message = (Fire1ServerMessage) mMessagePool.obtainMessage(ServerMessages.SERVER_MESSAGE_FIRE1);
                    message.set(SERVER_ID, 1000, pValueX, pValueY);
                    mServer.sendMessage(message);
                    mMessagePool.recycleMessage(message);
                }
            }
        } else if (mClient != null) {
            if (sHero2.life > 0) {
                Fire2ClientMessage message = (Fire2ClientMessage) mMessagePool.obtainMessage(ClientMessages.CLIENT_MESSAGE_FIRE2);
                message.set(SERVER_ID, 1000, pValueX, pValueY);
                mClient.sendMessage(message);
                mMessagePool.recycleMessage(message);
            }
        }
    }

    boolean can = true;


    private void analogLeft() {
        analogLeft = null;
        analogLeft = new AnalogOnScreenControl(rAnalogBase.getWidth() / 2, HEIGHT - (rAnalogBase.getHeight() + rAnalogBase.getHeight() / 2), camera, rAnalogBase, rAnalogKnob, 0.1f, 200,
                this.getVertexBufferObjectManager(),
                new IAnalogOnScreenControlListener() {

                    @Override
                    public void onControlChange(final BaseOnScreenControl pBaseOnScreenControl, final float pValueX, final float pValueY) {

                        if (pValueX != 0 && pValueY != 0) {
                            analogLeftServerClientHelper(pValueX, pValueY);
                            can = true;
                        } else if (can) {
                            analogLeftServerClientHelper(pValueX, pValueY);
                            can = false;
                            canTimer = true;
                            canTimer2 = true;
                        }
                    }


                    @Override
                    public void onControlClick(final AnalogOnScreenControl pAnalogOnScreenControl) {
                        //NoThing
                    }
                });
        analogLeft.getControlBase().setBlendFunction(GL10.GL_SRC_ALPHA, GL10.GL_ONE_MINUS_SRC_ALPHA);
        analogLeft.getControlBase().setScaleCenter(0, 128);
        analogLeft.getControlBase().setScale(1.25f);
        analogLeft.getControlKnob().setScale(1.25f);
        analogLeft.getControlBase().setAlpha(0.1f);
        analogLeft.getControlKnob().setAlpha(0.1f);
        analogLeft.refreshControlKnobPosition();

        scene.setChildScene(analogLeft);
    }


    private void analogLeftServerClientHelper(final float pValueX, final float pValueY) {
        if (mServer != null) {
            if (mClient != null) {
                if (sHero1.life > 0) {
                    //sHero1.getBody().setLinearVelocity(pValueX * sHero1.speed, pValueY * sHero1.speed);
                    analogLeftHelper(pValueX, pValueY);

                    if (pValueX < 0 && ( !sHero1.isFlippedHorizontal())) {
                        sHero1.setFlippedHorizontal(true);
                    } else if (pValueX > 0 && sHero1.isFlippedHorizontal()) {
                        sHero1.setFlippedHorizontal(false);
                    }

                    if (pValueX < 0 && ( !sHeroGun1.isFlippedHorizontal())) {
                        sHeroGun1.setFlippedHorizontal(true);
                    } else if (pValueX > 0 && sHeroGun1.isFlippedHorizontal()) {
                        sHeroGun1.setFlippedHorizontal(false);
                    }
                }
            }
        } else if (mClient != null) {
            if (sHero2.life > 0) {
                // sHero2.getBody().setLinearVelocity(pValueX * sHero2.speed, pValueY * sHero2.speed);
                analogLeftHelper(pValueX, pValueY);
            }
        }
    }


    private void analogLeftHelper(float x, float y) {
        if (mServer != null) {
            if (mClient != null) {
                MoveBoxServerMessage message = (MoveBoxServerMessage) mMessagePool.obtainMessage(ServerMessages.SERVER_MESSAGE_MOVE_BOX);
                message.set(SERVER_ID, 1000, x, y);
                mServer.sendMessage(message);
                mMessagePool.recycleMessage(message);
            }
        } else if (mClient != null) {
            MoveCircleClientMessage message = (MoveCircleClientMessage) mMessagePool.obtainMessage(ClientMessages.CLIENT_MESSAGE_MOVE_CIRCLE);
            message.set(SERVER_ID, 1000, x, y);
            mClient.sendMessage(message);
            mMessagePool.recycleMessage(message);
        }
    }

    int fire = 0;


    /**
     * After Any Shooting We Must Show Bullet Falling Down
     */
    public void shotCreat(float shotX, float shotY, boolean isFilip) { // Must Work On Animate To Be Better And Crate Some More Animations
        try {
            final Sprite sShot = new Sprite(shotX, shotY, rShot, getVertexBufferObjectManager());
            sShot.setFlippedHorizontal(new Random().nextBoolean());
            sShot.setZIndex(1);
            scene.attachChild(sShot);
            Path path = new Path(2).to(shotX, shotY).to(shotX + (new Random().nextBoolean() ? +5 : -5), shotY + 25);
            PathModifier pathmodifire = new PathModifier(1, path, EaseBounceOut.getInstance());
            sShot.registerEntityModifier(pathmodifire);
            RotationModifier rotate = new RotationModifier(0.75f, 0, 360);
            sShot.registerEntityModifier(rotate);
            pathmodifire.addModifierListener(new IModifierListener<IEntity>() { // Need This Modifier Just For Sort Scene.Child And Shot Gone Behind Of Hero

                @Override
                public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {

                }


                @Override
                public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                    scene.sortChildren();
                }
            });
            sShot.registerEntityModifier(new DelayModifier(3, new IEntityModifierListener() {

                @Override
                public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


                @Override
                public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                    runOnUpdateThread(new Runnable() {

                        @Override
                        public void run() {
                            scene.detachChild(sShot);
                            try {
                                sShot.dispose();
                            }
                            catch (AlreadyDisposedException e) {}
                            System.gc();
                        }
                    });
                }
            }));
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * User Can Use fast GunFireing But every 3 Shot Need 1 Coin
     */
    public void fastGunFireManager1() {
        if (mServer != null) {
            if (mClient != null) {
                if (sHero1.fireTime == 0.05f && ((Integer) sCoinCount.getUserData()) > 0) {
                    fire = fire + 1;
                    if (fire == G.FIRE_DEFULT) {
                        fire = 0;
                        int mony = ((Integer) sCoinCount.getUserData()) - 1;
                        sCoinCount.setUserData(mony);
                        HUDManager(sHero1.life, mony, ((Integer) sKillCount.getUserData()));
                    }
                } else if (((Integer) sCoinCount.getUserData()) <= 0) {
                    AnimatedSprite sFireSwitcher = (AnimatedSprite) HUD.getChildByTag(4);
                    sFireSwitcher.stopAnimation(0);

                    FastServerMessage message = (FastServerMessage) mMessagePool.obtainMessage(ServerMessages.SERVER_MESSAGE_FAST);
                    message.set(true, false);
                    mServer.sendMessage(message);
                    mMessagePool.recycleMessage(message);

                }
            }
        } else if (mClient != null) {
            //
        }
    }


    public void fastGunFireManager2() {
        if (mServer != null) {
            if (mClient != null) {
                //
            }
        } else if (mClient != null) {
            if (sHero2.fireTime == 0.05f && ((Integer) sCoinCount.getUserData()) > 0) {
                fire = fire + 1;
                if (fire == G.FIRE_DEFULT) {
                    fire = 0;
                    int mony = ((Integer) sCoinCount.getUserData()) - 1;
                    sCoinCount.setUserData(mony);
                    HUDManager(sHero2.life, mony, ((Integer) sKillCount.getUserData()));
                }
            } else if (((Integer) sCoinCount.getUserData()) <= 0) {
                AnimatedSprite sFireSwitcher = (AnimatedSprite) HUD.getChildByTag(4);
                sFireSwitcher.stopAnimation(0);

                FastClientMessage message = (FastClientMessage) mMessagePool.obtainMessage(ClientMessages.CLIENT_MESSAGE_FAST);
                message.set(false, false);
                mClient.sendMessage(message);
                mMessagePool.recycleMessage(message);

            }
        }
    }

    private boolean canTimer  = true;
    private boolean canTimer2 = true;


    private void timer() {
        TimerHandler timer = new TimerHandler(2, true, new ITimerCallback() {

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                if (mServer != null) {
                    if (mClient != null && !can && canTimer) {
                        TimerServerMessage message = (TimerServerMessage) mMessagePool.obtainMessage(ServerMessages.SERVER_MESSAGE_TIMER);
                        message.set(SERVER_ID, 8888, sHero1.getBody().getPosition().x, sHero1.getBody().getPosition().y, sHero1.getBody().getLinearVelocity().x,
                                sHero1.getBody().getLinearVelocity().y);
                        mServer.sendMessage(message);
                        mMessagePool.recycleMessage(message);
                        canTimer = false;
                    }
                } else if (mClient != null) {

                }
            }
        });
        scene.registerUpdateHandler(timer);
    }


    /**
     * To set Position
     */
    private void timer2() {
        TimerHandler timer = new TimerHandler(2, true, new ITimerCallback() {

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                if (mServer != null) {
                    if (mClient != null) {
                        //
                    }
                } else if (mClient != null && !can && canTimer2) {
                    Timer2ClientMessage message = (Timer2ClientMessage) mMessagePool.obtainMessage(ClientMessages.CLIENT_MESSAGE_TIMER2);
                    message.set(SERVER_ID, 22, sHero2.getBody().getPosition().x, sHero2.getBody().getPosition().y, sHero2.getBody().getLinearVelocity().x, sHero2.getBody().getLinearVelocity().y);
                    mClient.sendMessage(message);
                    mMessagePool.recycleMessage(message);
                    canTimer2 = false;
                }
            }
        });
        scene.registerUpdateHandler(timer);
    }


    private void heroAndGun() {
        int centerX = WIDTH / 2;
        int centerY = HEIGHT / 2;

        sHeroGun1 = new Sprite(0, 0, rHeroGun, getVertexBufferObjectManager());
        sHeroGun2 = new Sprite(0, 0, rHeroGun, getVertexBufferObjectManager());
        //sHero = new Hero(BaseActivityGame.this, centerX - (rHero.getWidth() / 2), centerY - (rHero.getHeight() / 2), rHero, getVertexBufferObjectManager());
        sHero1 = new Hero1(MultiPlayerGame.this, MAP_AREA[0] / 2 - (rHero.getWidth() / 2), MAP_AREA[1] / 2 - (rHero.getHeight() / 2), rHero, getVertexBufferObjectManager());
        sHero2 = new Hero2(MultiPlayerGame.this, MAP_AREA[0] / 2 - (rHero.getWidth() / 2), MAP_AREA[1] / 2 - (rHero.getHeight() / 2) - 100, rHero, getVertexBufferObjectManager());

        sHeroGun1.setZIndex(10);
        sHeroGun2.setZIndex(10);

        //. camera.setChaseEntity(sHero1);
        scene.attachChild(sHero1);
        scene.attachChild(sHero2);
        scene.attachChild(sHeroGun1);
        scene.attachChild(sHeroGun2);
    }


    private void HUDBuilder() {
        final AnimatedSprite sHealth = new AnimatedSprite(0, 0, rHealth, getVertexBufferObjectManager());
        sHealth.setZIndex(1);
        final AnimatedSprite sHP = new AnimatedSprite( -rHp.getWidth(), sHealth.getY() + 8.5f, rHp, getVertexBufferObjectManager());
        sHP.setTag(0);
        sHP.setZIndex(1);

        if (mServer != null) {
            if (mClient != null) {
                sHealth.animate(sHero1.reLifeTime, (sHero1.life > 0), new IAnimationListener() {

                    @Override
                    public void onAnimationStarted(AnimatedSprite pAnimatedSprite, int pInitialLoopCount) {}


                    @Override
                    public void onAnimationLoopFinished(AnimatedSprite pAnimatedSprite, int pRemainingLoopCount, int pInitialLoopCount) {
                        if (sHero1.life > 0 && sHero1.life < 10 && HUD.isVisible()) {
                            sHP.stopAnimation(0);
                            sHP.registerEntityModifier(new SequenceEntityModifier(
                                    new AlphaModifier(0.1f, 0, 1),
                                    new MoveXModifier(1, -sHP.getWidth(), sLife_Line.getX() + sLife_Line.getWidth()),
                                    new AlphaModifier(2, 1, 0),
                                    new MoveXModifier(0.1f, sLife_Line.getX() + sLife_Line.getWidth(), -sHP.getWidth())));
                            sHero1.life = sHero1.life + 1;
                            HUDManager(sHero1.life, (Integer) sCoinCount.getUserData(), ((Integer) sKillCount.getUserData()));
                        }
                    }


                    @Override
                    public void onAnimationFrameChanged(AnimatedSprite pAnimatedSprite, int pOldFrameIndex, int pNewFrameIndex) {
                        if (sHero1.life <= 0) {
                            pAnimatedSprite.stopAnimation();
                        }
                    }


                    @Override
                    public void onAnimationFinished(AnimatedSprite pAnimatedSprite) {}
                });
            }
        } else if (mClient != null) {
            sHealth.animate(sHero2.reLifeTime, (sHero2.life > 0), new IAnimationListener() {

                @Override
                public void onAnimationStarted(AnimatedSprite pAnimatedSprite, int pInitialLoopCount) {}


                @Override
                public void onAnimationLoopFinished(AnimatedSprite pAnimatedSprite, int pRemainingLoopCount, int pInitialLoopCount) {
                    if (sHero2.life > 0 && sHero2.life < 10 && HUD.isVisible()) {
                        sHP.stopAnimation(0);
                        sHP.registerEntityModifier(new SequenceEntityModifier(
                                new AlphaModifier(0.1f, 0, 1),
                                new MoveXModifier(1, -sHP.getWidth(), sLife_Line.getX() + sLife_Line.getWidth()),
                                new AlphaModifier(2, 1, 0),
                                new MoveXModifier(0.1f, sLife_Line.getX() + sLife_Line.getWidth(), -sHP.getWidth())));
                        sHero2.life = sHero2.life + 1;
                        HUDManager(sHero2.life, (Integer) sCoinCount.getUserData(), ((Integer) sKillCount.getUserData()));
                    }
                }


                @Override
                public void onAnimationFrameChanged(AnimatedSprite pAnimatedSprite, int pOldFrameIndex, int pNewFrameIndex) {
                    if (sHero2.life <= 0) {
                        pAnimatedSprite.stopAnimation();
                    }
                }


                @Override
                public void onAnimationFinished(AnimatedSprite pAnimatedSprite) {}
            });
        }

        sLife_Line = new Sprite(20, 0, rLife_Line, getVertexBufferObjectManager());
        sLife_Line.setAlpha(0.6f);

        sKillCount = new Sprite((WIDTH / 2) - (rKillCount.getWidth() / 2), 0, rKillCount, getVertexBufferObjectManager());
        sKillCount.setUserData(0);
        sKillCount.setAlpha(0.7f);

        sCoinCount = new Sprite(WIDTH - rCoinCount.getWidth() - 62, 4, rCoinCount, getVertexBufferObjectManager());
        sCoinCount.setAlpha(0.6f);
        //sCoinCount.setUserData(G.preferences.getInt("COIN", G.COIN_DEFULT));
        sCoinCount.setUserData(25);
        sCoinCount.setFlippedHorizontal(true);

        Rectangle healthRect = new Rectangle(sLife_Line.getX() + 32, sLife_Line.getY() + 10, sLife_Line.getWidth() - 39, sLife_Line.getHeight() - 18, getVertexBufferObjectManager());//180*30
        healthRect.setTag(1);
        healthRect.setAlpha(0.8f);

        Text txtMony = new Text(sCoinCount.getX(), sCoinCount.getY() + 6, fontMony, "9876543210", getVertexBufferObjectManager());
        txtMony.setTag(2);
        txtMony.setAlpha(0.7f);

        Text txtKill = new Text(sKillCount.getX(), sKillCount.getHeight(), fontKill, "9876543210", getVertexBufferObjectManager());
        txtKill.setTag(3);
        txtKill.setAlpha(0.7f);

        HUD_Spells();

        HUD.attachChild(sKillCount);
        HUD.attachChild(sLife_Line);
        HUD.attachChild(sCoinCount);
        HUD.attachChild(healthRect);// should Attach After "sLife_Line" To Draw InFront , They Have Zindex 1  
        HUD.attachChild(sHealth); // should Attach After "healthRect" To Draw InFront , They Have Zindex 1  
        HUD.attachChild(sHP); // should Attach After "sHealth" To Draw InFront , They Have Zindex 1  
        HUD.attachChild(txtKill); // attach on sKillCount
        HUD.attachChild(txtMony); // attach on sCoinCount
        camera.setHUD(HUD);

    }


    public void HUDManager(float health, int coin, int kill) { // This Metod Not Dynamical And Need To Chnage ! << But Work Good For (Life =< 10)
        Rectangle healthRect = (Rectangle) HUD.getChildByTag(1);
        Text txtMony = (Text) HUD.getChildByTag(2);
        Text txtKill = (Text) HUD.getChildByTag(3);

        healthRect.setWidth((sLife_Line.getWidth() - 39) - (18 * (10 - health))); // 18 = 180.weight / 10.health
        float red = (10 - health) / 10.0f;
        float green = health / 10.0f;
        healthRect.setColor(new Color(red, green, 0));

        //String strMony = new DecimalFormat("00,000").format(coin);
        //txtMony.setText(strMony);
        txtMony.setText("" + coin);

        txtKill.setText("" + kill);

        HUD.detachChild(healthRect);
        HUD.attachChild(healthRect);
        healthRect.setAlpha(0.8f);
        HUD.sortChildren();
    }


    public void HUD_HpAnimate(int health) {
        AnimatedSprite sHP = (AnimatedSprite) HUD.getChildByTag(0);
        sHP.stopAnimation(health);
        sHP.registerEntityModifier(new SequenceEntityModifier(
                new AlphaModifier(0.1f, 0, 1),
                new MoveXModifier(1, -sHP.getWidth(), sLife_Line.getX() + sLife_Line.getWidth()),
                new AlphaModifier(3, 1, 0),
                new MoveXModifier(0.1f, sLife_Line.getX() + sLife_Line.getWidth(), -sHP.getWidth())));
    }


    public void HUD_KillCounter() {
        int kill = ((Integer) sKillCount.getUserData()) + 1;
        sKillCount.setUserData(kill);
        if (mServer != null) {
            if (mClient != null) {
                HUDManager(sHero1.life, ((Integer) sCoinCount.getUserData()), kill);
            }
        } else if (mClient != null) {
            HUDManager(sHero2.life, ((Integer) sCoinCount.getUserData()), kill);
        }

        if (kill == mustKill) {
            soundVictory.play();
            HUD.setChildScene(pauseScene(0), false, true, true);
            scene.setChildScene(pauseScene(3), false, true, true);
        }
    }

    AnimatedSprite s8FireSpell = null;
    AnimatedSprite s4IceSpell  = null;
    AnimatedSprite sRainSpell  = null;


    private void HUD_Spells() {
        AnimatedSprite sFireSwitcher = new AnimatedSprite(WIDTH - rShotSwitcher.getWidth() - 4, rShotSwitcher.getHeight(), rShotSwitcher, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp() && HUD.isVisible()) {
                    if (mServer != null) {
                        if (mClient != null) {
                            final int index = this.getCurrentTileIndex();
                            if (index == 0 && ((Integer) sCoinCount.getUserData()) >= 4) {
                                this.stopAnimation(1);
                                soundGunSwitch.play();

                                FastServerMessage message = (FastServerMessage) mMessagePool.obtainMessage(ServerMessages.SERVER_MESSAGE_FAST);
                                message.set(true, true);
                                mServer.sendMessage(message);
                                mMessagePool.recycleMessage(message);

                            } else {
                                if (((Integer) sCoinCount.getUserData()) < 4 && index == 0) {
                                    G.toast("حداقل 4 سکه لازم است", false);
                                }
                                soundGunSwitch.play();
                                this.stopAnimation(0);
                                //sHero.fireTime = (1.25f - G.preferences.getFloat("G_GUN", G.DEFULT_GUN) * 0.1f);
                                FastServerMessage message = (FastServerMessage) mMessagePool.obtainMessage(ServerMessages.SERVER_MESSAGE_FAST);
                                message.set(true, false);
                                mServer.sendMessage(message);
                                mMessagePool.recycleMessage(message);
                            }
                        }
                    } else if (mClient != null) {
                        final int index = this.getCurrentTileIndex();
                        if (index == 0 && ((Integer) sCoinCount.getUserData()) >= 4) {
                            this.stopAnimation(1);

                            FastClientMessage message = (FastClientMessage) mMessagePool.obtainMessage(ClientMessages.CLIENT_MESSAGE_FAST);
                            message.set(false, true);
                            mClient.sendMessage(message);
                            mMessagePool.recycleMessage(message);

                            soundGunSwitch.play();
                        } else {
                            if (((Integer) sCoinCount.getUserData()) < 4 && index == 0) {
                                G.toast("حداقل 4 سکه لازم است", false);
                            }
                            soundGunSwitch.play();
                            this.stopAnimation(0);
                            //sHero.fireTime = (1.25f - G.preferences.getFloat("G_GUN", G.DEFULT_GUN) * 0.1f);
                            FastClientMessage message = (FastClientMessage) mMessagePool.obtainMessage(ClientMessages.CLIENT_MESSAGE_FAST);
                            message.set(false, false);
                            mClient.sendMessage(message);
                            mMessagePool.recycleMessage(message);

                        }
                    }

                }
                return true;
            };
        };
        if ( !sFireSwitcher.hasParent()) {
            sFireSwitcher.setTag(4);
            sFireSwitcher.setAlpha(0.85f);
            HUD.attachChild(sFireSwitcher);
            HUD.registerTouchArea(sFireSwitcher);
        }

        /*
         * Spells
         * NOTE (To Stop LIBC Errors !) : Can Create Any Spell Just At The Begin Of Game And Never Destroy Spells And Just Set Position And Use them ! ?
         * but We Cant Crate it More Than One in the Same Time Until Spell Destroy (Transform)
         * but What is Reasen Of LIBC Errors !
         */

        s4IceSpell = new AnimatedSprite((WIDTH / 2) + 75, HEIGHT - rSpell.getHeight(), rSpell, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp() && HUD.isVisible()) {
                    int life = 0;
                    if (mServer != null) {
                        if (mClient != null) {
                            life = sHero1.life;
                        }
                    } else if (mClient != null) {
                        life = sHero2.life;
                    }

                    if (this.getCurrentTileIndex() == 2 && life > 0 && ((Integer) sCoinCount.getUserData()) >= 2) {
                        //this.stopAnimation(3);
                        spellsCoolDown(1);

                        int mony = ((Integer) sCoinCount.getUserData()) - 1;
                        sCoinCount.setUserData(mony);
                        //editor.putInt("COIN", mony);
                        //editor.commit();
                        //PrefSecure.put(editor, "COIN", mony);
                        HUDManager(life, mony, ((Integer) sKillCount.getUserData()));

                        if (mServer != null) {
                            if (mClient != null) {
                                Spell1ServerMessage message = (Spell1ServerMessage) mMessagePool.obtainMessage(ServerMessages.SERVER_MESSAGE_SPELL1);
                                message.set(1);
                                mServer.sendMessage(message);
                                mMessagePool.recycleMessage(message);
                            }
                        } else if (mClient != null) {
                            Spell2ClientMessage message = (Spell2ClientMessage) mMessagePool.obtainMessage(ClientMessages.CLIENT_MESSAGE_SPELL2);
                            message.set(1);
                            mClient.sendMessage(message);
                            mMessagePool.recycleMessage(message);
                        }
                    } else if (((Integer) sCoinCount.getUserData()) < 2) {
                        G.toast("حداقل 2 سکه لازم است", false);
                    }
                }
                return true;
            };
        };

        s8FireSpell = new AnimatedSprite(s4IceSpell.getX() - 75, HEIGHT - rSpell.getHeight(), rSpell, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp() && HUD.isVisible()) {
                    int life = 0;
                    if (mServer != null) {
                        if (mClient != null) {
                            life = sHero1.life;
                        }
                    } else if (mClient != null) {
                        life = sHero2.life;
                    }
                    if (this.getCurrentTileIndex() == 4 && life > 0 && ((Integer) sCoinCount.getUserData()) >= 2) {
                        //this.stopAnimation(5);
                        spellsCoolDown(2);

                        int mony = ((Integer) sCoinCount.getUserData()) - 1;
                        sCoinCount.setUserData(mony);
                        //editor.putInt("COIN", mony);
                        //editor.commit();
                        //. PrefSecure.put(editor, "COIN", mony);
                        HUDManager(life, mony, ((Integer) sKillCount.getUserData()));

                        if (mServer != null) {
                            if (mClient != null) {
                                Spell1ServerMessage message = (Spell1ServerMessage) mMessagePool.obtainMessage(ServerMessages.SERVER_MESSAGE_SPELL1);
                                message.set(2);
                                mServer.sendMessage(message);
                                mMessagePool.recycleMessage(message);
                            }
                        } else if (mClient != null) {
                            Spell2ClientMessage message = (Spell2ClientMessage) mMessagePool.obtainMessage(ClientMessages.CLIENT_MESSAGE_SPELL2);
                            message.set(2);
                            mClient.sendMessage(message);
                            mMessagePool.recycleMessage(message);
                        }
                        soundSpellFire.play();
                    } else if (((Integer) sCoinCount.getUserData()) < 2) {
                        G.toast("حداقل 2 سکه لازم است", false);
                    }
                }
                return true;
            };
        };

        sRainSpell = new AnimatedSprite(s8FireSpell.getX() - 75, HEIGHT - rSpell.getHeight(), rSpell, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp() && HUD.isVisible()) {
                    int life = 0;
                    if (mServer != null) {
                        if (mClient != null) {
                            life = sHero1.life;
                        }
                    } else if (mClient != null) {
                        life = sHero2.life;
                    }
                    if (this.getCurrentTileIndex() == 0 && life > 0 && ((Integer) sCoinCount.getUserData()) >= 3) {
                        // this.stopAnimation(1);
                        spellsCoolDown(3);

                        int mony = ((Integer) sCoinCount.getUserData()) - 1;
                        sCoinCount.setUserData(mony);
                        //editor.putInt("COIN", mony);
                        //editor.commit();
                        //. PrefSecure.put(editor, "COIN", mony);
                        HUDManager(life, mony, ((Integer) sKillCount.getUserData()));

                        if (mServer != null) {
                            if (mClient != null) {
                                Spell1ServerMessage message = (Spell1ServerMessage) mMessagePool.obtainMessage(ServerMessages.SERVER_MESSAGE_SPELL1);
                                message.set(3);
                                mServer.sendMessage(message);
                                mMessagePool.recycleMessage(message);
                            }
                        } else if (mClient != null) {
                            Spell2ClientMessage message = (Spell2ClientMessage) mMessagePool.obtainMessage(ClientMessages.CLIENT_MESSAGE_SPELL2);
                            message.set(3);
                            mClient.sendMessage(message);
                            mMessagePool.recycleMessage(message);
                        }
                        soundSpellRain.play();
                    } else if (((Integer) sCoinCount.getUserData()) < 3) {
                        G.toast("حداقل 3 سکه لازم است", false);
                    }
                }
                return true;
            };
        };

        if ( !s8FireSpell.hasParent()) {

            //if (G.preferences.getFloat("G_SPELL1", G.DEFULT_SPELL) > 0 && G.preferences.getFloat("G_SPELLS", G.DEFULT_SPELLS) > 0) {
            if (SPELL_COUNT > 0) {
                s4IceSpell.stopAnimation(2);
            } else {
                s4IceSpell.stopAnimation(3);
            }

            //if (G.preferences.getFloat("G_SPELL2", G.DEFULT_SPELL) > 0 && G.preferences.getFloat("G_SPELLS", G.DEFULT_SPELLS) > 0) {
            if (SPELL_COUNT > 0) {
                s8FireSpell.stopAnimation(4);
            } else {
                s8FireSpell.stopAnimation(5);
            }
            //if (G.preferences.getFloat("G_SPELL3", G.DEFULT_SPELL) > 0 && G.preferences.getFloat("G_SPELLS", G.DEFULT_SPELLS) > 0) {
            if (SPELL_COUNT > 0) {
                sRainSpell.stopAnimation(0);
            } else {
                sRainSpell.stopAnimation(1);
            }

            s8FireSpell.setAlpha(0.75f);
            s4IceSpell.setAlpha(0.75f);
            sRainSpell.setAlpha(0.75f);

            HUD.attachChild(s8FireSpell);
            HUD.attachChild(s4IceSpell);
            HUD.attachChild(sRainSpell);
            HUD.registerTouchArea(s8FireSpell);
            HUD.registerTouchArea(s4IceSpell);
            HUD.registerTouchArea(sRainSpell);
        }
    }

    int                      spell_ice   = 0;
    int                      spell_fire  = 0;
    int                      spell_rain  = 0;

    private static final int SPELL_COUNT = 5;


    private void spellsCoolDown(int type) {
        switch (type) {
            case 1:
                spell_ice += 1;
                //if (spell_ice >= G.preferences.getFloat("G_SPELL1", G.DEFULT_SPELL)) {
                if (spell_ice >= SPELL_COUNT) {
                    s4IceSpell.stopAnimation(3);
                    s4IceSpell.clearEntityModifiers();
                    s4IceSpell.registerEntityModifier(new DelayModifier(5, new IEntityModifierListener() {

                        @Override
                        public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


                        @Override
                        public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                            //if (G.preferences.getFloat("G_SPELL1", G.DEFULT_SPELL) > 0) {
                            if (SPELL_COUNT > 0) {
                                s4IceSpell.stopAnimation(2);
                                spell_ice = 0;
                                soundSpellReady.play();
                            } else {
                                s4IceSpell.stopAnimation(3);
                            }
                        }
                    }));
                }
                break;
            case 2:
                spell_fire += 1;
                //if (spell_fire >= G.preferences.getFloat("G_SPELL2", G.DEFULT_SPELL)) {
                if (spell_fire >= SPELL_COUNT) {
                    s8FireSpell.stopAnimation(5);
                    s8FireSpell.clearEntityModifiers();
                    s8FireSpell.registerEntityModifier(new DelayModifier(5, new IEntityModifierListener() {

                        @Override
                        public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


                        @Override
                        public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                            //if (G.preferences.getFloat("G_SPELL2", G.DEFULT_SPELL) > 0) {
                            if (SPELL_COUNT > 0) {
                                s8FireSpell.stopAnimation(4);
                                spell_fire = 0;
                                soundSpellReady.play();
                            } else {
                                s8FireSpell.stopAnimation(5);
                            }

                        }
                    }));
                }
                break;
            case 3:
                spell_rain += 1;
                //if (spell_rain >= G.preferences.getFloat("G_SPELL3", G.DEFULT_SPELL)) {
                if (spell_rain >= SPELL_COUNT) {
                    sRainSpell.stopAnimation(1);
                    sRainSpell.clearEntityModifiers();
                    sRainSpell.registerEntityModifier(new DelayModifier(5, new IEntityModifierListener() {

                        @Override
                        public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


                        @Override
                        public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                            //if (G.preferences.getFloat("G_SPELL3", G.DEFULT_SPELL) > 0) {
                            if (SPELL_COUNT > 0) {
                                sRainSpell.stopAnimation(0);
                                spell_rain = 0;
                                soundSpellReady.play();
                            } else {
                                sRainSpell.stopAnimation(1);
                            }
                        }
                    }));
                }
                break;

        }
    }


    /**
     * Get a Xml File And Determine Map , Enemeys Create Position , And static Walls Position
     * (in Future Game Must Be More Flexible And Dynamical To Just Download a file And Load New Game !)
     */
    private void wallStaticBodyAndGameLevel(String level) {

        LevelLoader levelLoader = new LevelLoader();
        levelLoader.setAssetBasePath("level/");

        levelLoader.registerEntityLoader(LevelConstants.TAG_LEVEL, new IEntityLoader() { // Determine Map File

            @Override
            public IEntity onLoadEntity(final String pEntityName, final Attributes pAttributes) {
                String map = SAXUtils.getAttributeOrThrow(pAttributes, "map");
                MAP_AREA[0] = SAXUtils.getIntAttributeOrThrow(pAttributes, "width");
                MAP_AREA[1] = SAXUtils.getIntAttributeOrThrow(pAttributes, "height");
                TMXMAP(map);
                return scene;
            }
        });

        levelLoader.registerEntityLoader("wall", new IEntityLoader() {

            @Override
            public IEntity onLoadEntity(final String pEntityName, final Attributes pAttributes) { // Determine Walls Position
                final int fx = SAXUtils.getIntAttributeOrThrow(pAttributes, "fx");
                final int fy = SAXUtils.getIntAttributeOrThrow(pAttributes, "fy");
                final int tx = SAXUtils.getIntAttributeOrThrow(pAttributes, "tx");
                final int ty = SAXUtils.getIntAttributeOrThrow(pAttributes, "ty");
                final String type = SAXUtils.getAttributeOrThrow(pAttributes, "type");

                VertexBufferObjectManager vertexBufferObjectManager = getVertexBufferObjectManager();
                if (type.equals("line")) {
                    Line wall = new Line(fx, fy, tx, ty, 10, vertexBufferObjectManager);
                    wall.setAlpha(0.0f);

                    Body bWallBody = PhysicsFactory.createLineBody(myPhysicsWorld, wall, WALL_FIXTURE_DEF);
                    bWallBody.setUserData("wall");

                    return wall;
                } else {
                    throw new IllegalArgumentException();
                }
            }
        });

        levelLoader.registerEntityLoader("enemy_xy", new IEntityLoader() { //Determine Enemy Posotion Were To Create

            @Override
            public IEntity onLoadEntity(final String pEntityName, final Attributes pAttributes) {
                final float fx = SAXUtils.getIntAttributeOrThrow(pAttributes, "fx");
                final float fy = SAXUtils.getIntAttributeOrThrow(pAttributes, "fy");
                // final float tx = SAXUtils.getIntAttributeOrThrow(pAttributes, "tx");
                final float ty = SAXUtils.getIntAttributeOrThrow(pAttributes, "ty");
                final String type = SAXUtils.getAttributeOrThrow(pAttributes, "type");

                VertexBufferObjectManager vertexBufferObjectManager = getVertexBufferObjectManager();
                if (type.equals("enemyxy")) {
                    Rectangle rect = new Rectangle(fx, fy, 64, 64, vertexBufferObjectManager);
                    rect.setAlpha(0.0f);
                    enemyX.add(fx);
                    enemyY.add(fy);
                    return rect;
                } else {
                    throw new IllegalArgumentException();
                }
            }
        });

        try {
            levelLoader.loadLevelFromAsset(getAssets(), level + ".lvl");
            //File file = new File(G.DIR_APP + "/" + level + ".lvl");
            //InputStream targetStream = new FileInputStream(file);
            //   levelLoader.loadLevelFromStream(targetStream);
        }
        catch (final IOException e) {
            Debug.e(e);
        }
    }


    /*
     * We Have Path From Xml file And Then Can Create TMXTiledMap
     */
    private void TMXMAP(String path) {
        InputStream stream = null;
        try {
            TMXLoader tmxLoader =
                    new TMXLoader(getAssets(), getTextureManager(), TextureOptions.BILINEAR_PREMULTIPLYALPHA, getVertexBufferObjectManager(), new ITMXTilePropertiesListener() {

                        @Override
                        public void onTMXTileWithPropertiesCreated(TMXTiledMap pTMXTiledMap, TMXLayer pTMXLayer, TMXTile pTMXTile, TMXProperties<TMXTileProperty> pTMXTileProperties) {}
                    });

            mTMXTiledMap = tmxLoader.loadFromAsset(path);

            //File file = new File(G.DIR_APP + "/" + "map1.tmx");
            // stream = new FileInputStream(file);
            // mTMXTiledMap = tmxLoader.load(stream);

        }
        catch (TMXLoadException e) {
            Debug.e(e);
        } /*
          catch (FileNotFoundException e) {
             e.printStackTrace();
          } finally {
             try {
                 stream.close();
             }
             catch (IOException e) {
                 e.printStackTrace();
             }
           }*/

        TMXLayer tmxLayer = mTMXTiledMap.getTMXLayers().get(0);
        scene.attachChild(tmxLayer);
    }


    private void bodyFilterBuilder() {
        short CR_WALL = 1;
        short CR_HERO = 2;
        short CR_FIRE = 4;
        short CR_ENEMY = 8;
        short CR_EFIRE = 16;
        short CR_COIN = 32;
        short CR_SPELL = 64;
        short CR_FENEY = 128;

        /* And what should collide with what. */
        short MASK_WALL = (short) (CR_WALL + CR_HERO + CR_FIRE + CR_ENEMY + CR_EFIRE);
        short MASK_HERO = (short) (CR_WALL + CR_COIN + CR_ENEMY + CR_EFIRE + CR_FENEY);
        short MASK_FIRE = (short) (CR_WALL + CR_ENEMY + CR_EFIRE + CR_FENEY);
        short MASK_ENEMY = (short) (CR_WALL + CR_FIRE + CR_HERO + CR_ENEMY + CR_SPELL);
        short MASK_EFIRE = (short) (CR_WALL + CR_HERO + CR_FIRE + CR_FENEY);
        short MASK_COIN = (CR_HERO);
        short MASK_SPELL = (short) (CR_ENEMY + CR_FENEY);
        short MASK_FENEY = (short) (CR_FENEY + CR_FIRE + CR_HERO + CR_SPELL);

        WALL_FIXTURE_DEF = PhysicsFactory.createFixtureDef(0, 0.5f, 0.5f, false, CR_WALL, MASK_WALL, (short) 0);
        HERO_FIXTURE_DEF = PhysicsFactory.createFixtureDef(2, 0.3f, 0.0f, false, CR_HERO, MASK_HERO, (short) 0);
        FIRE_FIXTURE_DEF = PhysicsFactory.createFixtureDef(2.5f, 0.1f, 0.0f, false, CR_FIRE, MASK_FIRE, (short) 0);
        ENEMY_FIXTURE_DEF = PhysicsFactory.createFixtureDef(0.5f, 0.2f, 0.0f, false, CR_ENEMY, MASK_ENEMY, (short) 0);
        FIRE_E_FIXTURE_DEF = PhysicsFactory.createFixtureDef(2.5f, 0.1f, 0.0f, false, CR_EFIRE, MASK_EFIRE, (short) 0);
        COIN_FIXTURE_DEF = PhysicsFactory.createFixtureDef(0.5f, 0.1f, 0.0f, false, CR_COIN, MASK_COIN, (short) 0);
        SPELL_FIXTURE_DEF = PhysicsFactory.createFixtureDef(2.5f, 0.1f, 0.0f, false, CR_SPELL, MASK_SPELL, (short) 0);
        ENEMY_FLY_FIXTURE_DEF = PhysicsFactory.createFixtureDef(0.5f, 0.1f, 0.0f, false, CR_FENEY, MASK_FENEY, (short) 0);
    }


    @Override
    protected Dialog onCreateDialog(int id) {
        switch (id) {
            // Create dialog that allows user to choose either server, client,
            // or both
            case DIALOG_CHOOSE_ENVIRONMENT_ID:
                return new AlertDialog.Builder(this).setTitle("Choose server or client environment...").setCancelable(false)
                                                    .setPositiveButton("Client", new OnClickListener() {

                                                        @Override
                                                        public void onClick(DialogInterface dialog, int which) {
                                                            // If user selects to be a client, open a text box
                                                            // to enter the ip of a server to connect to
                                                            showDialog(DIALOG_ENTER_SERVER_IP);
                                                        }

                                                    })/*.setNeutralButton("Server", new OnClickListener() {
                                                      
                                                        @Override
                                                        public void onClick(DialogInterface dialog, int which) {
                                                            // If the user selects to be a server, create the
                                                            // server object and call initServer() on it
                                                            mServer = new MultiplayerServer(SERVER_PORT, mEngine);
                                                            mServer.initServer();
                                                      
                                                        }
                                                      
                                                      })*/.setNegativeButton("Server and Client", new OnClickListener() {

                                                        @Override
                                                        public void onClick(DialogInterface dialog, int which) {
                                                            // If the user selects to be both server and client,
                                                            // call the initServerAndClient method
                                                            /*initServerAndClient();
                                                            makeLevel();
                                                            camera.setChaseEntity(sHero1);
                                                            timer();
                                                            canFireDelay();*/
                                                        }

                                                    }).create();

            // Create the 'Enter IP' dialog, allowing users to enter a server
            // IP to connect to if they select to be solely a client
            case DIALOG_ENTER_SERVER_IP:
                final EditText editText = new EditText(this);
                editText.setText(PrefSecure.getString("SERVER_IP", ""));
                return new AlertDialog.Builder(this).setTitle("آدرس میزبان را وارد کنید...").setCancelable(false).setView(editText)
                                                    .setPositiveButton("اتصال", new OnClickListener() {

                                                        @Override
                                                        public void onClick(DialogInterface dialog, int which) {

                                                            // Set the mServerIP String to that of the edit text box
                                                            mServerIP = editText.getText().toString();
                                                            PrefSecure.put(editor, "SERVER_IP", mServerIP);
                                                            // Create a new client object, passing the server, port,
                                                            // engine and scene to our multiplayer client
                                                            mClient = new MultiplayerClient(mServerIP, SERVER_PORT, mEngine, scene);

                                                            // Initialize the client
                                                            mClient.initClient();
                                                            // sendClientMsgToServer();
                                                            //>>canFireDelay();
                                                            startTime = System.currentTimeMillis();
                                                        }
                                                    }).create();
        }
        return super.onCreateDialog(id);
    }


    // This method is called if a user selects to run as 
    // server & client via the dialog menu
    private void initServerAndClient() {
        // Create & initialize the server
        mServer = new MultiplayerServer(SERVER_PORT, mEngine);
        mServer.initServer();

        // We're allowing the thread to sleep for
        // a little bit to give the server time to start up
        // before initializing the client
        try {
            Thread.sleep(500);
        }
        catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Create & initialize the server
        mClient = new MultiplayerClient(mServerIP, SERVER_PORT, mEngine, scene);
        mClient.initClient();
    }

    public Dialog dialogServerIp;


    public void dialogServerIp(final String ip) {
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                dialogServerIp = new Dialog(MultiPlayerGame.this);
                LinearLayout layout = new LinearLayout(MultiPlayerGame.this);
                layout.setOrientation(LinearLayout.VERTICAL);
                G.setBackgroundDrawable(layout, G.getGradientDrawable("#e6e6e6", 12));

                final TextView txtIp = new TextView(MultiPlayerGame.this);
                txtIp.setText("میهمان باید این آدرس را وارد کند \n" + ip);
                txtIp.setGravity(Gravity.CENTER);
                txtIp.setTextColor(android.graphics.Color.parseColor("#CF000F"));
                txtIp.setTypeface(Typeface.DEFAULT_BOLD);
                txtIp.setTextSize(17);
                layout.addView(txtIp);

                dialogServerIp.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialogServerIp.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialogServerIp.setContentView(layout);
                dialogServerIp.setCancelable(false);

                try {
                    dialogServerIp.show();
                }
                catch (Exception e) {
                    e.printStackTrace();
                }

                dialogServerIp.setOnDismissListener(new OnDismissListener() {

                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        hideNavigation();
                    }
                });

            }
        });
    }


    @SuppressLint("NewApi")
    private void hideNavigation() {
        if (Build.VERSION.SDK_INT >= 19) { //KITKAT
            int flags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
            this.findViewById(android.R.id.content).setSystemUiVisibility(flags);
        }
    }


    /**
     * 1=pause & 2=gameOver & 3=victory
     */
    public MenuScene pauseScene(int action) {
        musicGame.pause();
        HUD.setVisible(false);

        MenuScene pauseGame = new MenuScene(camera);
        SpriteMenuItem background = null;

        if (action == 0) {
            background = new SpriteMenuItem(0, rShot, getVertexBufferObjectManager());
        } else if (action == 1) {

            background = new SpriteMenuItem(0, rDialogMain, getVertexBufferObjectManager());
            AnimatedSpriteMenuItem resumeBtn = new AnimatedSpriteMenuItem(1, rDialogButton, getVertexBufferObjectManager());
            AnimatedSpriteMenuItem quiteBtn = new AnimatedSpriteMenuItem(2, rDialogButton, getVertexBufferObjectManager());
            AnimatedSprite header = new AnimatedSprite( -26, -93, rDialogHeader, getVertexBufferObjectManager());
            Sprite result = new Sprite(background.getX() + (background.getWidth() / 2) - (rDialogResult.getWidth() / 2), -5, rDialogResult, getVertexBufferObjectManager());
            header.stopAnimation(0);

            Text txtTime = new Text(result.getX() + 180, result.getY() + 88, fontKill, "9876543210:", getVertexBufferObjectManager());
            txtTime.setText(getTime());
            Text txtMony = new Text(result.getX() + 180, txtTime.getY() - 40, fontKill, "9876543210", getVertexBufferObjectManager());
            Text txtHit = new Text(result.getX() + 180, txtTime.getY() - 75, fontKill, "9876543210", getVertexBufferObjectManager());
            txtMony.setText("" + money);
            if (mServer != null) {
                if (mClient != null) {
                    txtHit.setText("" + gotHit1);
                }
            } else if (mClient != null) {
                txtHit.setText("" + gotHit2);
            }

            background.setPosition((WIDTH / 2) - (rDialogMain.getWidth() / 2), (HEIGHT / 2) - (rDialogMain.getHeight() / 2));
            quiteBtn.setPosition(background.getX() + 45, background.getY() + background.getHeight() - 45);
            resumeBtn.setPosition(background.getX() + background.getWidth() - 45 - quiteBtn.getWidth(), background.getY() + background.getHeight() - 45);
            resumeBtn.stopAnimation(1);

            // header.setAlpha(0.75f);
            // quiteBtn.setAlpha(0.75f);
            // resumeBtn.setAlpha(0.75f);
            // background.setAlpha(0.75f);

            background.attachChild(header);
            background.attachChild(result);
            background.attachChild(txtTime);
            background.attachChild(txtMony);
            background.attachChild(txtHit);

            pauseGame.addMenuItem(background);
            pauseGame.addMenuItem(resumeBtn);
            pauseGame.addMenuItem(quiteBtn);

        } else if (action == 2) {

            //editor.putInt("LOSE", G.preferences.getInt("LOSE", 0) + 1);
            //editor.commit();
            //. PrefSecure.put(editor, "LOSE", PrefSecure.getInt("LOSE", 0) + 1);

            background = new SpriteMenuItem(0, rDialogMain, getVertexBufferObjectManager());
            AnimatedSpriteMenuItem quiteBtn = new AnimatedSpriteMenuItem(2, rDialogButton, getVertexBufferObjectManager());
            AnimatedSprite header = new AnimatedSprite( -26, -93, rDialogHeader, getVertexBufferObjectManager());
            Sprite over = new Sprite(65, -10, rDialogOver, getVertexBufferObjectManager());
            header.stopAnimation(2);

            // background.setAlpha(0.75f);
            // quiteBtn.setAlpha(0.75f);
            // header.setAlpha(0.75f);
            // over.setAlpha(0.75f);

            background.attachChild(header);
            background.attachChild(over);

            background.setPosition((WIDTH / 2) - (rDialogMain.getWidth() / 2), (HEIGHT / 2) - (rDialogMain.getHeight() / 2));
            quiteBtn.setPosition(background.getX() + (background.getWidth() / 2) - (rDialogButton.getWidth() / 2), background.getY() + over.getHeight() - 5);

            pauseGame.addMenuItem(background);
            pauseGame.addMenuItem(quiteBtn);

        } else if (action == 3) {

            //editor.putInt("WIN", G.preferences.getInt("WIN", 0) + 1);
            //editor.commit();
            //. PrefSecure.put(editor, "WIN", PrefSecure.getInt("WIN", 0) + 1);

            background = new SpriteMenuItem(0, rDialogMain, getVertexBufferObjectManager());
            AnimatedSprite header = new AnimatedSprite( -25, -107, rDialogHeader, getVertexBufferObjectManager());
            Sprite result = new Sprite(background.getX() + (background.getWidth() / 2) - (rDialogResult.getWidth() / 2), -5, rDialogResult, getVertexBufferObjectManager());
            // Sprite victory =  new Sprite(background.getX() + (background.getWidth() / 2) - (rDialogVictory.getWidth() / 2), 130, rDialogVictory, getVertexBufferObjectManager());
            SpriteMenuItem victory = new SpriteMenuItem(3, rDialogVictory, getVertexBufferObjectManager());
            header.stopAnimation(1);

            background.setPosition((WIDTH / 2) - (rDialogMain.getWidth() / 2), (HEIGHT / 2) - (rDialogMain.getHeight() / 2));
            victory.setPosition((WIDTH / 2) - (rDialogVictory.getWidth() / 2), (HEIGHT / 2) + 30);

            Text txtTime = new Text(result.getX() + 180, result.getY() + 88, fontKill, "9876543210:", getVertexBufferObjectManager());
            txtTime.setText(getTime());
            Text txtMony = new Text(result.getX() + 180, txtTime.getY() - 40, fontKill, "9876543210", getVertexBufferObjectManager());
            Text txtHit = new Text(result.getX() + 180, txtTime.getY() - 75, fontKill, "9876543210", getVertexBufferObjectManager());
            txtMony.setText("" + money);
            if (mServer != null) {
                if (mClient != null) {
                    txtHit.setText("" + gotHit1);
                }
            } else if (mClient != null) {
                txtHit.setText("" + gotHit2);
            }

            // header.setAlpha(0.75f);
            // result.setAlpha(0.75f);
            // background.setAlpha(0.75f);

            background.attachChild(header);
            background.attachChild(result);
            background.attachChild(txtTime);
            background.attachChild(txtMony);
            background.attachChild(txtHit);

            background.setPosition((WIDTH / 2) - (rDialogMain.getWidth() / 2), (HEIGHT / 2) - (rDialogMain.getHeight() / 2));
            pauseGame.addMenuItem(background);
            pauseGame.addMenuItem(victory);

        }

        SpriteMenuItem shine = new SpriteMenuItem(4, rDialogShine, getVertexBufferObjectManager());
        SpriteMenuItem camera = new SpriteMenuItem(4, rDialogCamera, getVertexBufferObjectManager());
        shine.setPosition(camera.getX() + 341.5f, -48);
        camera.setPosition(shine.getX() + 27.5f, shine.getY() + 27.5f);
        shine.registerEntityModifier(new LoopEntityModifier(new RotationModifier(3, 0, 360)));
        pauseGame.addMenuItem(shine);
        pauseGame.addMenuItem(camera);

        pauseGame.setBackgroundEnabled(false);
        pauseGame.setOnMenuItemClickListener(this);
        pauseGame.setPosition(0, camera.getHeight() + background.getHeight());

        MoveYModifier mod = new MoveYModifier(0.5f, pauseGame.getY() * 2, (HEIGHT / 2) - (rDialogMain.getHeight())) {

            @Override
            protected void onModifierFinished(IEntity pItem) {}
        };
        pauseGame.registerEntityModifier(mod);

        if (action != 0) {
            elapsedTime = elapsedTime + (System.currentTimeMillis() - startTime);
            canElapse = false;
            canStart = false;
        }
        return pauseGame;
    }


    /**
     * 0=background & 1=resume & 2=quite
     */
    @Override
    public boolean onMenuItemClicked(MenuScene pMenuScene, IMenuItem pMenuItem, float pMenuItemLocalX, float pMenuItemLocalY) {
        switch (pMenuItem.getID()) {
            case 1: //1=resume
                if (scene.hasChildScene()) {
                    scene.clearChildScene();
                    HUD.clearChildScene();
                    scene.setChildScene(analogLeft);
                    analogLeft.setChildScene(analogRight);
                    HUD.setVisible(true);

                    startTime = System.currentTimeMillis();
                    canElapse = true;
                    canStart = true;
                    //. Log.i("TIME", "RESUME : " + getTime());
                    musicGame.resume();
                }
                //. Log.i("COIN", "" + money);
                return true;
            case 2: //2=quite
                MultiPlayerGame.this.finish();
                //. Log.i("COIN", "" + money);
                return true;
            case 3: //3=victory
                G.sendGoogleEvent("MultiPlayerGame", "onMenuItemClicked", "victory()");
                MultiPlayerGame.this.finish();
                //. Log.i("COIN", "" + money);
                return true;
            case 4:
                G.sendGoogleEvent("MultiPlayerGame", "onMenuItemClicked", "captureScreen()");
                captureScreen();
                return true;
            default:
                return false;
        }
    }


    private void captureScreen() {
        new Thread(new Runnable() {

            @Override
            public void run() {
                soundCamera.play();
                File file = new File(G.DIR_APP + "/screenshot.png");
                if (file.exists()) {
                    file.delete();
                }

                final ScreenCapture screenCapture = new ScreenCapture();
                scene.attachChild(screenCapture);

                final int viewWidth = mRenderSurfaceView.getWidth();
                final int viewHeight = mRenderSurfaceView.getHeight();

                screenCapture.capture(0, 0, viewWidth, viewHeight, G.DIR_APP + "/screenshot.png",
                        new IScreenCaptureCallback() {

                    @Override
                    public void onScreenCaptured(final String pFilePath) {
                        MultiPlayerGame.this.runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                //  Toast.makeText(BaseActivityGame.this, "Screenshot: " + pFilePath + " taken!", Toast.LENGTH_SHORT).show();
                                writeOnBitMap();
                            }
                        });
                    }


                    @Override
                    public void onScreenCaptureFailed(final String pFilePath, final Exception pException) {
                        MultiPlayerGame.this.runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                G.toast("خطا ، تصویر گرفته نشد !", false);
                            }
                        });
                    }
                });
            }
        }).start();
    }


    private Bitmap overlay(Bitmap bmp1, Bitmap bmp2) {
        Bitmap bmOverlay = Bitmap.createBitmap(bmp1.getWidth(), bmp1.getHeight(), bmp1.getConfig());
        Canvas canvas = new Canvas(bmOverlay);
        canvas.drawBitmap(bmp1, new Matrix(), null);
        canvas.drawBitmap(bmp2, bmp1.getWidth() / 2 - bmp2.getWidth() / 2, bmp1.getHeight() - bmp2.getHeight(), null);
        return bmOverlay;
    }


    private void writeOnBitMap() {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap screenBitmap = BitmapFactory.decodeFile(G.DIR_APP + "/screenshot.png", options);
        Bitmap bazaarBitmap = BitmapFactory.decodeResource(G.context.getResources(), R.drawable.ic_launcher);
        Bitmap imageBitmap = overlay(screenBitmap, bazaarBitmap).copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(imageBitmap);

        float density = G.context.getResources().getDisplayMetrics().density;
        float width = G.context.getResources().getDisplayMetrics().widthPixels;
        //float height = G.context.getResources().getDisplayMetrics().heightPixels;

        drawText(canvas, width / 2, density * 48, width, "شوالیه سبز", android.graphics.Color.GREEN);
        //drawText(canvas, width / 2, density * 96, width, "Name : " + G.preferences.getString("NAME", ". . ."), android.graphics.Color.CYAN);
        drawText(canvas, width / 2, density * 96, width, "Name : " + PrefSecure.getString("NAME", ". . ."), android.graphics.Color.CYAN);
        drawText(canvas, width / 2, density * 144, width / 1.25f, " Kill : " + sKillCount.getUserData(), android.graphics.Color.RED);

        writeOutPut(imageBitmap);
    }


    private void drawText(Canvas canvas, float x, float y, float scale, String text, int color) {
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setColor(color);
        paint.setStyle(Style.FILL);
        paint.setTextSize(scale / 18);
        paint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        paint.setTextAlign(Align.CENTER);

        // paint.setTypeface(Typeface.createFromAsset(G.context.getAssets(), "BNazanin.ttf"));

        canvas.drawText(text, x, y, paint);

        paint.setStrokeWidth(1.5f);
        paint.setColor(android.graphics.Color.BLACK);
        paint.setStyle(Style.STROKE);
        canvas.drawText(text, x, y, paint);
    }


    private void writeOutPut(Bitmap image) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        image.compress(CompressFormat.PNG, 0 /*ignored for PNG*/, bos);
        byte[] bitmapdata = bos.toByteArray();

        FileOutputStream fos = null;
        try {
            File file = new File(G.DIR_APP + "/screenshot.png");
            file.createNewFile();
            fos = new FileOutputStream(file);
            fos.write(bitmapdata);
        }
        catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                fos.flush();
                fos.close();
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
        sharePic();
    }


    public void sharePic() {
        String shareBody = "«شوالیه سبز»"
                + "\n"
                + "https://goo.gl/Nz12Wg";

        File file = new File(G.DIR_APP + "/screenshot.png");
        Uri uri = Uri.fromFile(file);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/*");
        intent.putExtra(android.content.Intent.EXTRA_SUBJECT, "«شوالیه سبز»");
        intent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        startActivity(intent);

    }


    private String getTime() {
        long elapsed = elapsedTime + (System.currentTimeMillis() - startTime);
        Log.e("TIME", "E + " + elapsedTime + " ( " + System.currentTimeMillis() + " - " + startTime + " ) ");
        int mm = (int) (elapsed / 60000);
        int ss = ((int) (elapsed % 60000)) / 1000;

        //Log.i("LOG", "mm : " + mm + " ss : " + ss); // some bug is in there ! not so big And no Important !!
        String time = mm + ":" + ss;
        if (mm < 10) {
            time = "0" + mm + ":" + ss;
        }
        if (ss < 10) {
            time = mm + ":" + "0" + ss;
        }
        return time;
    }


    @Override
    public void onStart() {
        super.onStart();
        EasyTracker.getInstance(this).activityStart(this);
    }


    @Override
    public void onStop() {
        super.onStop();
        EasyTracker.getInstance(this).activityStop(this);
    }
}
