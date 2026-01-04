package com.freestyler.greenknight.criss;

import java.io.InputStream;
import java.util.Random;
import org.andengine.audio.music.Music;
import org.andengine.audio.music.MusicFactory;
import org.andengine.audio.sound.Sound;
import org.andengine.audio.sound.SoundFactory;
import org.andengine.engine.camera.SmoothCamera;
import org.andengine.engine.camera.hud.HUD;
import org.andengine.engine.options.EngineOptions;
import org.andengine.engine.options.ScreenOrientation;
import org.andengine.engine.options.resolutionpolicy.RatioResolutionPolicy;
import org.andengine.entity.IEntity;
import org.andengine.entity.modifier.LoopEntityModifier;
import org.andengine.entity.modifier.PathModifier;
import org.andengine.entity.modifier.PathModifier.IPathModifierListener;
import org.andengine.entity.modifier.PathModifier.Path;
import org.andengine.entity.modifier.ScaleModifier;
import org.andengine.entity.modifier.SequenceEntityModifier;
import org.andengine.entity.scene.IOnSceneTouchListener;
import org.andengine.entity.scene.Scene;
import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.entity.sprite.Sprite;
import org.andengine.entity.sprite.batch.SpriteBatch;
import org.andengine.extension.tmx.TMXLayer;
import org.andengine.extension.tmx.TMXLoader;
import org.andengine.extension.tmx.TMXLoader.ITMXTilePropertiesListener;
import org.andengine.extension.tmx.TMXProperties;
import org.andengine.extension.tmx.TMXTile;
import org.andengine.extension.tmx.TMXTileProperty;
import org.andengine.extension.tmx.TMXTiledMap;
import org.andengine.extension.tmx.util.exception.TMXLoadException;
import org.andengine.input.touch.TouchEvent;
import org.andengine.opengl.texture.TextureOptions;
import org.andengine.opengl.texture.atlas.bitmap.BitmapTextureAtlas;
import org.andengine.opengl.texture.atlas.bitmap.BitmapTextureAtlasTextureRegionFactory;
import org.andengine.opengl.texture.atlas.bitmap.BuildableBitmapTextureAtlas;
import org.andengine.opengl.texture.atlas.bitmap.source.EmptyBitmapTextureAtlasSource;
import org.andengine.opengl.texture.atlas.bitmap.source.IBitmapTextureAtlasSource;
import org.andengine.opengl.texture.atlas.bitmap.source.decorator.BaseBitmapTextureAtlasSourceDecorator;
import org.andengine.opengl.texture.atlas.buildable.builder.BlackPawnTextureAtlasBuilder;
import org.andengine.opengl.texture.atlas.buildable.builder.ITextureAtlasBuilder.TextureAtlasBuilderException;
import org.andengine.opengl.texture.region.ITextureRegion;
import org.andengine.opengl.texture.region.TiledTextureRegion;
import org.andengine.ui.activity.BaseGameActivity;
import org.andengine.util.debug.Debug;
import org.andengine.util.modifier.IModifier.DeepCopyNotSupportedException;
import org.andengine.util.modifier.ease.EaseSineInOut;
import com.freestyler.greenknight.multiplayer.MultiPlayerActivity;
import com.google.analytics.tracking.android.EasyTracker;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint.Style;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import ir.tapsell.tapsellvideosdk.developer.DeveloperInterface;


/**
 * @author Javad
 * Jan 17, 2017 1:02:13 PM
 */
public class BaseActivityHome extends BaseGameActivity {

    private static final int            WIDTH            = 800;
    private static final int            HEIGHT           = 480;

    public Scene                        scene;
    private SmoothCamera                camera;
    public HUD                          HUD              = new HUD();
    private TMXTiledMap                 mTMXTiledMap;

    public TiledTextureRegion           rHero, rLg_E, rBg_E, rSkull_E, rBat_E;

    private BuildableBitmapTextureAtlas atlas2;
    public TiledTextureRegion           rBarrelRed, rBarrelBrown, rBox, rBigFire, rSmallFire;
    public ITextureRegion               rRock, rTreeBlue1, rTreeBlue2, rTreeBlue3, rTreeGreen1, rTreeGreen2, rTreeGreen3;
    public ITextureRegion               rMenu;

    private Music                       musicHome;
    public Sound                        noThing;

    private boolean                     canResumeTapsell = false;


    @Override
    public EngineOptions onCreateEngineOptions() {
        camera = new SmoothCamera(0, 0, WIDTH, HEIGHT, 0, 0, 0);
        EngineOptions engineOptions = new EngineOptions(true, ScreenOrientation.LANDSCAPE_FIXED, new RatioResolutionPolicy(WIDTH, HEIGHT), camera);
        engineOptions.getAudioOptions().setNeedsMusic(true);
        engineOptions.getAudioOptions().setNeedsSound(true);
        return engineOptions;
    }


    @Override
    public void onCreateResources(OnCreateResourcesCallback pOnCreateResourcesCallback) throws Exception {
        BitmapTextureAtlasTextureRegionFactory.setAssetBasePath("gfx/");

        BuildableBitmapTextureAtlas atlas = new BuildableBitmapTextureAtlas(getTextureManager(), 1024, 1024);
        rHero = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "game/hero.png", 8, 8);
        rLg_E = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "enemy/lg_e.png", 3, 3);
        rBg_E = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "enemy/bg_e.png", 5, 4);
        rSkull_E = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "enemy/skull.png", 4, 4);
        rBat_E = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "enemy/bat_e.png", 4, 3);
        rMenu = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "home/menu.png");

        atlas2 = new BuildableBitmapTextureAtlas(getTextureManager(), 1024, 1024);
        rBarrelRed = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas2, this, "home/Barrel_red.png", 2, 2);
        rBarrelBrown = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas2, this, "home/Barrel_brown.png", 2, 2);
        rBox = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas2, this, "home/box.png", 2, 2);
        rBigFire = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas2, this, "home/fire_big.png", 4, 3);
        rSmallFire = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas2, this, "home/fire_small.png", 3, 2);
        rRock = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas2, this, "home/rock.png");
        rTreeBlue1 = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas2, this, "home/tree_blue_1.png");
        rTreeBlue2 = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas2, this, "home/tree_blue_2.png");
        rTreeBlue3 = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas2, this, "home/tree_blue_3.png");
        rTreeGreen1 = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas2, this, "home/tree_green_1.png");
        rTreeGreen2 = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas2, this, "home/tree_green_2.png");
        rTreeGreen3 = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas2, this, "home/tree_green_3.png");

        try {
            atlas.build(new BlackPawnTextureAtlasBuilder<IBitmapTextureAtlasSource, BitmapTextureAtlas>(0, 1, 1));
            atlas2.build(new BlackPawnTextureAtlasBuilder<IBitmapTextureAtlasSource, BitmapTextureAtlas>(0, 1, 1));
        }
        catch (TextureAtlasBuilderException e) {
            e.printStackTrace();
        }
        atlas.load();
        atlas2.load();

        MusicFactory.setAssetBasePath("sfx/");
        SoundFactory.setAssetBasePath("sfx/");
        try {
            musicHome = MusicFactory.createMusicFromAsset(getMusicManager(), this, "game/home.mp3");
            musicHome.setLooping(true);
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        pOnCreateResourcesCallback.onCreateResourcesFinished();
    }


    @Override
    public synchronized void onPauseGame() {
        if (musicHome != null && musicHome.isPlaying()) {
            musicHome.pause();
        }
        super.onPauseGame();
    }


    @Override
    public synchronized void onResumeGame() {
        if (musicHome != null && !musicHome.isPlaying()) {
            musicHome.play();
        }
        super.onResumeGame();
    }


    @Override
    protected synchronized void onResume() {
        super.onResume();
        hideNavigation();
        if (canResumeTapsell && new Random().nextBoolean() && new Random().nextBoolean()) {
            canResumeTapsell = false;
            showVideo();

            G.sendGoogleEvent("Home", "showVideo", "showVideo()");
        }
    }


    private void showVideo() {
        DeveloperInterface.getInstance(getApplicationContext()).showNewVideo(this,
                DeveloperInterface.TAPSELL_DIRECT_ADD_REQUEST_CODE,
                DeveloperInterface.DEFAULT_MIN_AWARD,
                DeveloperInterface.VideoPlay_TYPE);
    }


    private void enableTapsell() {
        canResumeTapsell = true;
    }


    @Override
    protected void onCreate(Bundle pSavedInstanceState) {
        super.onCreate(pSavedInstanceState);
    }


    @Override
    public void onCreateScene(OnCreateSceneCallback pOnCreateSceneCallback) throws Exception {
        scene = new Scene();

        TMXMAP("tmx/home.tmx");

        manageTouchScene();
        heroes();
        otherScene();
        stayEnemys();
        runEnemys();
        manageTrees();
        menu();

        pOnCreateSceneCallback.onCreateSceneFinished(scene);
    }


    private void menu() {

        Sprite menu1 = new Sprite(830, 5, rMenu, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float pTouchAreaLocalX, float pTouchAreaLocalY) {
                if (pSceneTouchEvent.isActionUp()) {
                    G.sendGoogleEvent("Home", "menu", "Single");

                    enableTapsell();
                    G.toast("تک نفره در حال ساخت . . .", false);
                    return true;
                }
                return false;
            }
        };
        menu1.attachChild(getTextSprite(Color.WHITE, 30, "تک نفره", 42, menu1.getY() + 5));

        Sprite menu2 = new Sprite(menu1.getX(), menu1.getY() + menu1.getHeight() + 5, rMenu, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float pTouchAreaLocalX, float pTouchAreaLocalY) {
                if (pSceneTouchEvent.isActionUp()) {
                    G.sendGoogleEvent("Home", "menu", "MultiPlayer");

                    enableTapsell();
                    intentToClass(MultiPlayerActivity.class);
                    return true;
                }
                return false;
            }
        };
        menu2.attachChild(getTextSprite(Color.WHITE, 30, "دو نفره", 42, menu1.getY() + 5)); //!?

        Sprite menu3 = new Sprite(menu1.getX(), menu2.getY() + menu2.getHeight() + 5, rMenu, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float pTouchAreaLocalX, float pTouchAreaLocalY) {
                if (pSceneTouchEvent.isActionUp()) {
                    G.sendGoogleEvent("Home", "menu", "Lig");

                    enableTapsell();
                    intentToClass(BaseActivityMenu.class);
                    return true;
                }
                return false;
            }
        };
        menu3.attachChild(getTextSprite(Color.WHITE, 30, "لیگ آنلاین", 26, menu1.getY() + 5)); //!?

        Sprite menu4 = new Sprite(menu1.getX(), menu3.getY() + menu3.getHeight() + 5, rMenu, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float pTouchAreaLocalX, float pTouchAreaLocalY) {
                if (pSceneTouchEvent.isActionUp()) {
                    G.sendGoogleEvent("Home", "menu", "OnlineFight");

                    enableTapsell();
                    G.toast("مبارزه آنلاین در حال ساخت . . .", false);
                    return true;
                }
                return false;
            }
        };
        menu4.attachChild(getTextSprite(Color.WHITE, 28, "مبارزه آنلاین", 18, menu1.getY() + 4)); //!?

        scene.registerTouchArea(menu1);
        scene.registerTouchArea(menu2);
        scene.registerTouchArea(menu3);
        scene.registerTouchArea(menu4);
        scene.attachChild(menu1);
        scene.attachChild(menu2);
        scene.attachChild(menu3);
        scene.attachChild(menu4);

        Path path1 = new Path(4).to(menu1.getX(), menu1.getY()).to(menu1.getX() - 5, menu1.getY()).to(menu1.getX() + 10, menu1.getY()).to(menu1.getX(), menu1.getY());
        Path path2 = new Path(4).to(menu2.getX(), menu2.getY()).to(menu2.getX() + 5, menu2.getY()).to(menu2.getX() - 10, menu2.getY()).to(menu2.getX(), menu2.getY());
        Path path3 = new Path(4).to(menu3.getX(), menu3.getY()).to(menu3.getX() - 5, menu3.getY()).to(menu3.getX() + 10, menu3.getY()).to(menu3.getX(), menu3.getY());
        Path path4 = new Path(4).to(menu4.getX(), menu4.getY()).to(menu4.getX() + 5, menu4.getY()).to(menu4.getX() - 10, menu4.getY()).to(menu4.getX(), menu4.getY());

        menu1.registerEntityModifier(new LoopEntityModifier(new PathModifier(2.5f, path1)));
        menu2.registerEntityModifier(new LoopEntityModifier(new PathModifier(2.5f, path2)));
        menu3.registerEntityModifier(new LoopEntityModifier(new PathModifier(2.5f, path3)));
        menu4.registerEntityModifier(new LoopEntityModifier(new PathModifier(2.5f, path4)));
    }


    private void runEnemys() {
        final AnimatedSprite lg = new AnimatedSprite(875, 175, rLg_E, getVertexBufferObjectManager());
        lg.animate(new long[]{ 105, 110, 115, 120, 125, 130 }, 0, 5, true);
        lg.setFlippedHorizontal(true);

        Path path = new Path(6).to(875, 175).to(675, 275).to(350, 330).to(575, 50).to(785, -70).to(875, 175);
        lg.registerEntityModifier(new LoopEntityModifier(new PathModifier(32, path, new IPathModifierListener() {

            @Override
            public void onPathWaypointStarted(PathModifier pPathModifier, IEntity pEntity, int pWaypointIndex) {}


            @Override
            public void onPathWaypointFinished(PathModifier pPathModifier, IEntity pEntity, int pWaypointIndex) {
                switch (pWaypointIndex) {
                    case 0:
                        break;
                    case 1:
                        lg.setFlippedHorizontal(false);
                        break;
                    case 2:
                        break;
                    case 3:
                        lg.setFlippedHorizontal(false);
                        break;
                    case 4:
                        lg.setFlippedHorizontal(true);
                        break;
                    case 5:
                        lg.setFlippedHorizontal(false);
                        break;

                }
            }


            @Override
            public void onPathStarted(PathModifier pPathModifier, IEntity pEntity) {}


            @Override
            public void onPathFinished(PathModifier pPathModifier, IEntity pEntity) {}
        }, EaseSineInOut.getInstance())));

        final AnimatedSprite bg = new AnimatedSprite(95, 625, rBg_E, getVertexBufferObjectManager());
        bg.animate(new long[]{ 135, 135, 135, 135, 135, 135 }, 0, 5, true);

        Path path2 = new Path(5).to(95, 625).to(330, 345).to(32, 250).to(740, 440).to(885, 700);
        bg.registerEntityModifier(new LoopEntityModifier(new PathModifier(35, path2, new IPathModifierListener() {

            @Override
            public void onPathWaypointStarted(PathModifier pPathModifier, IEntity pEntity, int pWaypointIndex) {}


            @Override
            public void onPathWaypointFinished(PathModifier pPathModifier, IEntity pEntity, int pWaypointIndex) {
                switch (pWaypointIndex) {
                    case 0:
                        bg.setFlippedHorizontal(true);
                        break;
                    case 1:
                        bg.setFlippedHorizontal(false);
                        break;
                    case 2:
                        break;
                    case 3:
                        break;
                    case 4:
                        bg.setFlippedHorizontal(false);
                        break;
                }
            }


            @Override
            public void onPathStarted(PathModifier pPathModifier, IEntity pEntity) {}


            @Override
            public void onPathFinished(PathModifier pPathModifier, IEntity pEntity) {}
        }, EaseSineInOut.getInstance())));

        final AnimatedSprite skull = new AnimatedSprite( -128, -128, rSkull_E, getVertexBufferObjectManager());
        skull.animate(new long[]{ 185, 175, 185, 175 }, 6, 9, true);

        Path path3 = new Path(3).to( -128, -128).to(175, 100).to( -128, 280);
        skull.registerEntityModifier(new LoopEntityModifier(new PathModifier(15, path3, new IPathModifierListener() {

            @Override
            public void onPathWaypointStarted(PathModifier pPathModifier, IEntity pEntity, int pWaypointIndex) {
                switch (pWaypointIndex) {
                    case 0:
                        skull.setFlippedHorizontal(false);
                        break;
                    case 1:
                        skull.setFlippedHorizontal(true);
                        break;
                    case 2:
                        break;
                }
            }


            @Override
            public void onPathWaypointFinished(PathModifier pPathModifier, IEntity pEntity, int pWaypointIndex) {}


            @Override
            public void onPathStarted(PathModifier pPathModifier, IEntity pEntity) {}


            @Override
            public void onPathFinished(PathModifier pPathModifier, IEntity pEntity) {}
        }, EaseSineInOut.getInstance())));

        final AnimatedSprite bat = new AnimatedSprite(1024, 575, rBat_E, getVertexBufferObjectManager());
        bat.animate(new long[]{ 75, 75, 75, 75, 75, 75 }, 0, 5, true);

        Path path4 = new Path(5).to(1024, 575).to(875, 420).to(740, 445).to(543, 250).to(675, 1024);
        bat.registerEntityModifier(new LoopEntityModifier(new PathModifier(20, path4, new IPathModifierListener() {

            @Override
            public void onPathWaypointStarted(PathModifier pPathModifier, IEntity pEntity, int pWaypointIndex) {
                //Log.i("INDEX", "" + pWaypointIndex);
                switch (pWaypointIndex) {
                    case 0:
                        bat.setFlippedHorizontal(true);
                        break;
                    case 1:
                        break;
                    case 2:
                        break;
                    case 3:
                        bat.setFlippedHorizontal(false);
                        break;
                }
            }


            @Override
            public void onPathWaypointFinished(PathModifier pPathModifier, IEntity pEntity, int pWaypointIndex) {}


            @Override
            public void onPathStarted(PathModifier pPathModifier, IEntity pEntity) {}


            @Override
            public void onPathFinished(PathModifier pPathModifier, IEntity pEntity) {}
        }, EaseSineInOut.getInstance())));

        scene.attachChild(lg);
        scene.attachChild(bg);
        scene.attachChild(skull);
        scene.attachChild(bat);
    }


    private void stayEnemys() {
        AnimatedSprite skull = new AnimatedSprite(10, 500, rSkull_E, getVertexBufferObjectManager());
        skull.animate(new long[]{ 125, 125, 125, 125, 125, 125 }, 0, 5, true); //stay
        // skull.animate(new long[]{ 200, 200, 200, 200 }, 6, 9, true); // run

        AnimatedSprite lg = new AnimatedSprite(70, 570, rLg_E, getVertexBufferObjectManager());
        lg.animate(new long[]{ 105, 110, 115, 120, 125, 130 }, 0, 5, true);
        lg.setFlippedHorizontal(true);

        AnimatedSprite smallFile = new AnimatedSprite(70, 500, rSmallFire, getVertexBufferObjectManager());
        smallFile.animate(new long[]{ 95, 95, 95, 95 }, 0, 3, true);
        Sprite rock = new Sprite(smallFile.getX() - 2.5f, smallFile.getY() + 32, rRock, getVertexBufferObjectManager());

        scene.attachChild(rock);
        scene.attachChild(smallFile);
        scene.attachChild(skull);
        scene.attachChild(lg);

    }


    private void otherScene() {
        AnimatedSprite redBarrel1 = new AnimatedSprite(710, 25, rBarrelRed, getVertexBufferObjectManager());
        AnimatedSprite redBarrel2 = new AnimatedSprite(760, 10, rBarrelRed, getVertexBufferObjectManager());
        AnimatedSprite redBarrel3 = new AnimatedSprite(760, 50, rBarrelRed, getVertexBufferObjectManager());
        AnimatedSprite brownBarrel1 = new AnimatedSprite(225, 215, rBarrelBrown, getVertexBufferObjectManager());
        AnimatedSprite brownBarrel2 = new AnimatedSprite(275, 200, rBarrelBrown, getVertexBufferObjectManager());
        redBarrel3.stopAnimation(1);
        brownBarrel2.stopAnimation(1);

        AnimatedSprite box1 = new AnimatedSprite(20, 400, rBox, getVertexBufferObjectManager());
        AnimatedSprite box2 = new AnimatedSprite(75, 435, rBox, getVertexBufferObjectManager());
        AnimatedSprite box3 = new AnimatedSprite(70, 375, rBox, getVertexBufferObjectManager());
        box3.stopAnimation(1);

        scene.attachChild(redBarrel1);
        scene.attachChild(redBarrel2);
        scene.attachChild(redBarrel3);
        scene.attachChild(brownBarrel1);
        scene.attachChild(brownBarrel2);
        scene.attachChild(box1);
        scene.attachChild(box2);
        scene.attachChild(box3);
    }


    private void heroes() {
        AnimatedSprite bigFire = new AnimatedSprite(880, 310, rBigFire.getWidth() / 1.5f, rBigFire.getHeight() / 1.5f, rBigFire, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float pTouchAreaLocalX, float pTouchAreaLocalY) {
                if (pSceneTouchEvent.isActionUp()) {
                    this.registerEntityModifier(new SequenceEntityModifier(new ScaleModifier(0.25f, 1, 2), new ScaleModifier(0.750f, 2, 1)));

                    G.sendGoogleEvent("Home", "bigFire", "onAreaTouched()");
                }
                return false;
            }
        };
        bigFire.setScaleCenter(bigFire.getWidth() / 2, bigFire.getHeight());
        scene.registerTouchArea(bigFire);
        bigFire.animate(100);
        Sprite rock = new Sprite(bigFire.getX() + 5, bigFire.getY() + 45, rRock, getVertexBufferObjectManager());

        final AnimatedSprite heroGreen = new AnimatedSprite( -64, 50, rHero, getVertexBufferObjectManager());
        AnimatedSprite heroRed = new AnimatedSprite(bigFire.getX() + 75, bigFire.getY() - 32, rHero, getVertexBufferObjectManager());
        AnimatedSprite heroBlue = new AnimatedSprite(bigFire.getX() + 55, bigFire.getY() + 32, rHero, getVertexBufferObjectManager());
        AnimatedSprite heroCyan = new AnimatedSprite(bigFire.getX() - 25, bigFire.getY() - 25, rHero, getVertexBufferObjectManager());
        AnimatedSprite heroBlak = new AnimatedSprite(bigFire.getX() - 70, bigFire.getY() + 25, rHero, getVertexBufferObjectManager());

        heroRed.setFlippedHorizontal(true);
        heroBlue.setFlippedHorizontal(true);

        heroGreen.animate(new long[]{ 125, 125, 125, 125 }, 0, 3, true); // run
        //heroGreen.animate(new long[]{ 105, 125, 125, 125 }, 4, 7, true); // stay
        heroRed.animate(new long[]{ 110, 125, 125, 125 }, 16, 19, true); // stay
        heroBlue.animate(new long[]{ 115, 125, 125, 125 }, 28, 31, true); // stay
        heroCyan.animate(new long[]{ 120, 125, 125, 125 }, 40, 43, true); // stay
        heroBlak.animate(new long[]{ 125, 125, 125, 125 }, 52, 55, true); // stay

        scene.attachChild(heroGreen);
        scene.attachChild(heroRed);
        scene.attachChild(heroBlue);
        scene.attachChild(heroCyan);
        scene.attachChild(heroBlak);

        scene.attachChild(rock);
        scene.attachChild(bigFire);

        Path path = new Path(7).to( -128, 125).to(275, 125).to(bigFire.getX(), heroRed.getY() - 75).to(500, 250).to(175, -128).to(275, 125).to( -128, 250);
        heroGreen.registerEntityModifier(new LoopEntityModifier(new PathModifier(25, path, new IPathModifierListener() {

            @Override
            public void onPathWaypointStarted(PathModifier pPathModifier, IEntity pEntity, int pWaypointIndex) {}


            @Override
            public void onPathWaypointFinished(PathModifier pPathModifier, IEntity pEntity, int pWaypointIndex) {
                switch (pWaypointIndex) {
                    case 0:
                        break;
                    case 1:
                        heroGreen.setFlippedHorizontal(true);
                        break;
                    case 2:
                        break;
                    case 3:
                        heroGreen.setFlippedHorizontal(false);
                        break;
                    case 4:
                        heroGreen.setFlippedHorizontal(true);
                        break;
                    case 5:
                        heroGreen.setFlippedHorizontal(false);
                        break;
                    case 6:
                        heroGreen.setFlippedHorizontal(true);
                        break;
                }
            }


            @Override
            public void onPathStarted(PathModifier pPathModifier, IEntity pEntity) {}


            @Override
            public void onPathFinished(PathModifier pPathModifier, IEntity pEntity) {}
        }, EaseSineInOut.getInstance())));

    }

    SpriteBatch blueTreesBatch;


    private void manageTrees() {
        int height = 640;

        SpriteBatch greenTreesBatch = new SpriteBatch(atlas2, 6, this.getVertexBufferObjectManager());
        greenTreesBatch.draw(rTreeGreen3, 350, height - rTreeGreen3.getHeight(), rTreeGreen3.getWidth(), rTreeGreen3.getHeight(), 1, 1, 1, 1);
        greenTreesBatch.draw(rTreeGreen1, 280, height - rTreeGreen1.getHeight(), rTreeGreen1.getWidth(), rTreeGreen1.getHeight(), 1, 1, 1, 1);
        greenTreesBatch.draw(rTreeGreen2, 100, height - rTreeGreen2.getHeight(), rTreeGreen2.getWidth(), rTreeGreen2.getHeight(), 1, 1, 1, 1);
        greenTreesBatch.draw(rTreeGreen1, 850, height - rTreeGreen1.getHeight(), rTreeGreen1.getWidth(), rTreeGreen1.getHeight(), 1, 1, 1, 1);
        greenTreesBatch.draw(rTreeGreen3, 700, height - rTreeGreen3.getHeight(), rTreeGreen3.getWidth(), rTreeGreen3.getHeight(), 1, 1, 1, 1);
        greenTreesBatch.draw(rTreeGreen2, 550, height - rTreeGreen2.getHeight(), rTreeGreen2.getWidth(), rTreeGreen2.getHeight(), 1, 1, 1, 1);
        greenTreesBatch.submit();

        height = 745;
        blueTreesBatch = new SpriteBatch(atlas2, 7, this.getVertexBufferObjectManager());
        blueTreesBatch.draw(rTreeBlue1, 50, height - rTreeBlue1.getHeight(), rTreeBlue1.getWidth(), rTreeBlue1.getHeight(), 1, 1, 1, 1);
        blueTreesBatch.draw(rTreeBlue3, 120, height - rTreeBlue3.getHeight(), rTreeBlue3.getWidth(), rTreeBlue3.getHeight(), 1, 1, 1, 1);
        blueTreesBatch.draw(rTreeBlue2, 300, height - rTreeBlue2.getHeight(), rTreeBlue2.getWidth(), rTreeBlue2.getHeight(), 1, 1, 1, 1);
        blueTreesBatch.draw(rTreeBlue3, 620, height - rTreeBlue3.getHeight(), rTreeBlue3.getWidth(), rTreeBlue3.getHeight(), 1, 1, 1, 1);
        blueTreesBatch.draw(rTreeBlue2, 450, height - rTreeBlue2.getHeight(), rTreeBlue2.getWidth(), rTreeBlue2.getHeight(), 1, 1, 1, 1);
        blueTreesBatch.draw(rTreeBlue1, 770, height - rTreeBlue1.getHeight(), rTreeBlue1.getWidth(), rTreeBlue1.getHeight(), 1, 1, 1, 1);
        blueTreesBatch.draw(rTreeBlue1, 400, height - rTreeBlue1.getHeight(), rTreeBlue1.getWidth(), rTreeBlue1.getHeight(), 1, 1, 1, 1);
        blueTreesBatch.submit();

        scene.attachChild(greenTreesBatch);
        scene.attachChild(blueTreesBatch);
    }


    private void manageTouchScene() {
        camera.setBounds(0, 0, 1024, 640);
        camera.setBoundsEnabled(true);
        camera.setMaxVelocity(500, 500);

        scene.setOnSceneTouchListener(new IOnSceneTouchListener() {

            float x = 0, y = 0;


            @Override
            public boolean onSceneTouchEvent(Scene pScene, TouchEvent pSceneTouchEvent) {

                if (pSceneTouchEvent.isActionDown()) {
                    x = pSceneTouchEvent.getX();
                    y = pSceneTouchEvent.getY();
                }
                if (pSceneTouchEvent.isActionMove()) {
                    float xx = pSceneTouchEvent.getX() - x;
                    float yy = pSceneTouchEvent.getY() - y;
                    camera.setCenter(camera.getCenterX() - xx, camera.getCenterY() - yy);
                    if ((blueTreesBatch.getX() + xx > -50 && blueTreesBatch.getX() + xx < 150)) {
                        blueTreesBatch.setPosition(blueTreesBatch.getX() + xx, blueTreesBatch.getY());
                    }
                    if ((blueTreesBatch.getY() + yy > -75 && blueTreesBatch.getY() + yy < 0)) {
                        blueTreesBatch.setPosition(blueTreesBatch.getX(), blueTreesBatch.getY() + yy);
                    }
                }
                return false;
            }
        });
    }


    private Sprite getTextSprite(final int color, final float size, final String text, float x, float y) {
        BitmapTextureAtlas mAtlas = new BitmapTextureAtlas(getTextureManager(), text.length() * 29, 42, TextureOptions.BILINEAR);
        final IBitmapTextureAtlasSource baseTextureSource = new EmptyBitmapTextureAtlasSource(text.length() * 29, 42);
        final IBitmapTextureAtlasSource decoratedTextureAtlasSource = new BaseBitmapTextureAtlasSourceDecorator(baseTextureSource) {

            @Override
            protected void onDecorateBitmap(Canvas pCanvas) throws Exception {
                this.mPaint.setAntiAlias(true);
                this.mPaint.setColor(color);
                this.mPaint.setStyle(Style.FILL);
                this.mPaint.setTextSize(size);
                this.mPaint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
                // this.mPaint.setTextAlign(Align.CENTER);

                pCanvas.drawText(text, 0, 33, this.mPaint);

                this.mPaint.setStrokeWidth(1.5f);
                this.mPaint.setColor(android.graphics.Color.BLACK);
                this.mPaint.setStyle(Style.STROKE);
                pCanvas.drawText(text, 0, 33, this.mPaint);
            }


            @Override
            public BaseBitmapTextureAtlasSourceDecorator deepCopy() {
                throw new DeepCopyNotSupportedException();
            }
        };

        ITextureRegion mRegion = BitmapTextureAtlasTextureRegionFactory.createFromSource(mAtlas, decoratedTextureAtlasSource, 0, 0);
        mAtlas.load();

        //  Log.e("BITMAP",
        //         "Reion : " + mRegion.getWidth() + " × " + mRegion.getHeight() + " ATLAS : " + decoratedTextureAtlasSource.getTextureWidth() + " " + decoratedTextureAtlasSource.getTextureHeight());
        Sprite sText = new Sprite(x, y, mRegion, getVertexBufferObjectManager());
        return sText;
    }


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


    private void intentToClass(final Class<?> pcalss) {
        Intent intent = new Intent(BaseActivityHome.this, pcalss);
        BaseActivityHome.this.startActivity(intent);
    }


    @SuppressLint("NewApi")
    private void hideNavigation() {
        if (Build.VERSION.SDK_INT >= 19) { //KITKAT
            int flags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
            this.findViewById(android.R.id.content).setSystemUiVisibility(flags);
        }
    }


    @Override
    public void onPopulateScene(Scene pScene, OnPopulateSceneCallback pOnPopulateSceneCallback) throws Exception {
        pOnPopulateSceneCallback.onPopulateSceneFinished();
    }


    @Override
    public void onBackPressed() {
        dialogExit();
        //super.onBackPressed();
    }


    private void dialogExit() {
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                Dialog dialog = new Dialog(BaseActivityHome.this);
                // dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialog.setContentView(R.layout.dialog_exit);
                dialog.setCancelable(true);

                LinearLayout layout = (LinearLayout) dialog.findViewById(R.id.lytDialogExitMain);
                G.setBackgroundDrawable(layout, G.getGradientDrawable("#FFFFFF", 12));

                ImageView imgTelegram = (ImageView) dialog.findViewById(R.id.imgDialogExitTelegram);
                ImageView imgInstagram = (ImageView) dialog.findViewById(R.id.imgDialogExitInstagram);
                ImageView imgAparat = (ImageView) dialog.findViewById(R.id.imgDialogExitAparat);
                ImageView imgShoko = (ImageView) dialog.findViewById(R.id.imgDialogExitShoko);
                TextView txtComment = (TextView) dialog.findViewById(R.id.txtDialogExitComment);
                TextView txtYes = (TextView) dialog.findViewById(R.id.txtDialogExitYes);
                TextView txtNo = (TextView) dialog.findViewById(R.id.txtDialogExitNo);

                G.setBackgroundDrawable(txtComment, G.getGradientDrawable("#1E824C", 12));
                G.setBackgroundDrawable(txtYes, G.getGradientDrawable("#CF000F", 12));
                G.setBackgroundDrawable(txtNo, G.getGradientDrawable("#22313F", 12));

                exitViewClick(dialog, imgTelegram, 0);
                exitViewClick(dialog, imgInstagram, 2);
                exitViewClick(dialog, imgAparat, 6);
                exitViewClick(dialog, imgShoko, 1);
                exitViewClick(dialog, txtYes, 3);
                exitViewClick(dialog, txtNo, 4);
                exitViewClick(dialog, txtComment, 5);

                try {
                    dialog.show();
                }
                catch (Exception e) {
                    e.printStackTrace();
                }

                dialog.setOnDismissListener(new OnDismissListener() {

                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        hideNavigation();
                    }
                });
            }
        });
    }


    private void exitViewClick(final Dialog dialog, View view, final int action) {
        view.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                switch (action) {
                    case 0:
                        telegram();
                        break;
                    case 1:
                        shoko();
                        break;
                    case 2:
                        instagram();
                        break;
                    case 3:
                        System.exit(0);
                        break;
                    case 4:
                        dialog.dismiss();
                        break;
                    case 5:
                        G.sendGoogleEvent("Home", "comment", "comment()");
                        MarketsComment.comment();
                        break;
                    case 6:
                        aparat();
                        break;
                }
            }
        });

    }


    private void aparat() {
        G.sendGoogleEvent("Home", "Sosial", "aparat()");

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://www.aparat.com/GreenKnight"));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setPackage("com.android.chrome");
        try {
            startActivity(intent);
        }
        catch (ActivityNotFoundException ex) {
            intent.setPackage(null);
            startActivity(intent);
        }
    }


    private void telegram() {
        G.sendGoogleEvent("Home", "Sosial", "telegram()");

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://telegram.me/joinchat/BAQDB0GCS-bZQtj2R4XJpw"));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setPackage("org.telegram.messenger");
        try {
            startActivity(intent);
        }
        catch (ActivityNotFoundException ex) {
            intent.setPackage(null);
            startActivity(intent);
        }
    }


    private void shoko() {
        G.sendGoogleEvent("Home", "Sosial", "shoko()");

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://telegram.me/joinchat/AsvbvT-AXfJMauENNXI5Pg"));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setPackage("org.telegram.messenger");
        try {
            startActivity(intent);
        }
        catch (ActivityNotFoundException ex) {
            intent.setPackage(null);
            startActivity(intent);
        }
    }


    private void instagram() {
        G.sendGoogleEvent("Home", "Sosial", "instagram()");

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/_u/greenknight.ir"));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setPackage("com.instagram.android");
        try {
            startActivity(intent);
        }
        catch (ActivityNotFoundException ex) {
            intent.setPackage(null);
            startActivity(intent);
        }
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
