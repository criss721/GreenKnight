package com.freestyler.greenknight.criss;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import org.andengine.audio.music.MusicFactory;
import org.andengine.audio.sound.Sound;
import org.andengine.audio.sound.SoundFactory;
import org.andengine.engine.camera.Camera;
import org.andengine.engine.options.EngineOptions;
import org.andengine.engine.options.ScreenOrientation;
import org.andengine.engine.options.resolutionpolicy.RatioResolutionPolicy;
import org.andengine.entity.scene.Scene;
import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.entity.sprite.Sprite;
import org.andengine.entity.text.Text;
import org.andengine.input.touch.TouchEvent;
import org.andengine.opengl.font.StrokeFont;
import org.andengine.opengl.texture.ITexture;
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
import org.andengine.util.IDisposable.AlreadyDisposedException;
import org.andengine.util.color.Color;
import org.andengine.util.modifier.IModifier.DeepCopyNotSupportedException;
import org.json.JSONArray;
import org.json.JSONException;
import org.jsoup.Connection.Method;
import org.jsoup.Connection.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import com.bumptech.glide.Glide;
import com.google.analytics.tracking.android.EasyTracker;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Paint.Style;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Html;
import android.text.InputFilter;
import android.text.Spanned;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager.BadTokenException;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ScrollView;
import android.widget.TextView;
import ir.tapsell.tapsellvideosdk.developer.CheckCtaAvailabilityResponseHandler;
import ir.tapsell.tapsellvideosdk.developer.DeveloperInterface;


/**
 * @author Javad
 * Nov 14, 2016 3:07:00 PM
 */
public class BaseActivitySettings extends BaseGameActivity {

    private static final int          WIDTH      = 800;
    private static final int          HEIGHT     = 480;
    public Scene                      scene;

    private TiledTextureRegion        rSpell, rHero, rCoin, rShine, rIcons, rLevel;
    private ITextureRegion            rSettingBackGround, rShadow;

    private StrokeFont                fontMony, fontMony_y, fontMony_b, fontMony_r, fontMony_g;
    private Text                      txtMony;
    private AnimatedSprite            level;

    private SharedPreferences.Editor  editor;

    private ArrayList<AnimatedSprite> arrayIcons = new ArrayList<AnimatedSprite>();
    private ArrayList<AnimatedSprite> arrayShine = new ArrayList<AnimatedSprite>();
    private ArrayList<Text>           arrayText  = new ArrayList<Text>();

    private ImageView                 imgAvatar;

    private Sound                     soundUpgrade, soundPickup, soundCant;


    @Override
    protected void onDestroy() {
        super.onDestroy();
        // PrefSecure.run(editor, false, new String[]{ "KILL" });
    }


    @Override
    protected void onCreate(Bundle pSavedInstanceState) {
        super.onCreate(pSavedInstanceState);
        editor = G.preferences.edit();

        // PrefSecure.run(editor, true, new String[]{ "KILL" });
    }


    @Override
    public EngineOptions onCreateEngineOptions() {
        Camera camera = new Camera(0, 0, WIDTH, HEIGHT);
        EngineOptions engineOptions = new EngineOptions(true, ScreenOrientation.LANDSCAPE_FIXED, new RatioResolutionPolicy(WIDTH, HEIGHT), camera);
        engineOptions.getAudioOptions().setNeedsMusic(true);
        engineOptions.getAudioOptions().setNeedsSound(true);
        return engineOptions;
    }


    @Override
    public void onCreateResources(OnCreateResourcesCallback pOnCreateResourcesCallback) throws Exception {
        BitmapTextureAtlasTextureRegionFactory.setAssetBasePath("gfx/");

        BuildableBitmapTextureAtlas atlas = new BuildableBitmapTextureAtlas(getTextureManager(), 1024, 1024);
        rSettingBackGround = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "setting/setting.png");
        rShadow = BitmapTextureAtlasTextureRegionFactory.createFromAsset(atlas, this, "setting/shadow.png");
        rCoin = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "setting/coin.png", 3, 2);
        rSpell = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "hud/spells.png", 3, 3);
        rHero = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "setting/hero.png", 3, 2);
        rShine = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "setting/shine.png", 3, 3);
        rIcons = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "setting/icons.png", 5, 2);
        rLevel = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(atlas, this, "setting/level.png", 4, 3);

        try {
            atlas.build(new BlackPawnTextureAtlasBuilder<IBitmapTextureAtlasSource, BitmapTextureAtlas>(0, 1, 1));
        }
        catch (TextureAtlasBuilderException e) {
            e.printStackTrace();
        }
        atlas.load();

        ITexture strokeFontTexture = new BitmapTextureAtlas(this.getTextureManager(), 128, 62, TextureOptions.BILINEAR);
        ITexture strokeFontTexture2 = new BitmapTextureAtlas(this.getTextureManager(), 128, 62, TextureOptions.BILINEAR);
        ITexture strokeFontTexture3 = new BitmapTextureAtlas(this.getTextureManager(), 512, 96, TextureOptions.BILINEAR);
        fontMony = new StrokeFont(this.getFontManager(), strokeFontTexture, Typeface.create(Typeface.DEFAULT, Typeface.BOLD), 32, true, Color.WHITE, 2, Color.BLACK);
        fontMony_y = new StrokeFont(this.getFontManager(), strokeFontTexture2, Typeface.create(Typeface.DEFAULT, Typeface.BOLD), 32, true, Color.YELLOW, 2, Color.BLACK);
        fontMony_b = new StrokeFont(this.getFontManager(), strokeFontTexture3, Typeface.create(Typeface.DEFAULT, Typeface.BOLD), 32, true, Color.BLUE, 2, Color.BLACK);
        fontMony_r = new StrokeFont(this.getFontManager(), strokeFontTexture, Typeface.create(Typeface.DEFAULT, Typeface.BOLD), 32, true, Color.RED, 2, Color.BLACK);
        fontMony_g = new StrokeFont(this.getFontManager(), strokeFontTexture, Typeface.create(Typeface.DEFAULT, Typeface.BOLD), 32, true, Color.GREEN, 2, Color.BLACK);

        fontMony.load();
        fontMony_y.load();
        fontMony_b.load();
        fontMony_r.load();
        fontMony_g.load();

        MusicFactory.setAssetBasePath("sfx/");
        SoundFactory.setAssetBasePath("sfx/");

        try {
            soundUpgrade = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/upgrade.mp3");
            soundPickup = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/pickup.mp3");
            soundCant = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/cant.mp3");
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        pOnCreateResourcesCallback.onCreateResourcesFinished();
    }


    @Override
    public void onCreateScene(OnCreateSceneCallback pOnCreateSceneCallback) throws Exception {

        makeBaseScene();
        attachSpells();
        makeIcons();
        showScore();
        makeText();
        textName();

        for (AnimatedSprite icon: arrayIcons) {
            icon.stopAnimation(arrayIcons.indexOf(icon));
            scene.registerTouchArea(icon);
            scene.attachChild(icon);
            arrayShine.add(new AnimatedSprite(icon.getX(), icon.getY(), rShine, getVertexBufferObjectManager()));
        }

        for (AnimatedSprite shine: arrayShine) {
            shine.animate(new long[]{ 85, 75, 75, 75, 75, 75, 75, 75, new Random().nextInt(6000) + 4000 }, 0, 8, true);
            scene.attachChild(shine);
        }

        for (Text text: arrayText) {
            scene.attachChild(text);
        }
        pOnCreateSceneCallback.onCreateSceneFinished(scene);
    }


    private void textName() {
        //Sprite sName = new Sprite(75, 56, getRegion(android.graphics.Color.CYAN, 32, G.preferences.getString("NAME", "پروفایل شما (کلیک کنید)")), getVertexBufferObjectManager()) {
        Sprite sName = new Sprite(75, 56, getRegion(android.graphics.Color.CYAN, 32, PrefSecure.getString("NAME", "پروفایل شما (کلیک کنید)")), getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float pTouchAreaLocalX, float pTouchAreaLocalY) {
                if (pSceneTouchEvent.isActionUp()) {
                    G.sendGoogleEvent("Setting", "sName", "sNameClick");

                    getNameDialog(this);
                    //if (G.preferences.getString("TEAM", "").equals("")) {
                    if (PrefSecure.getString("TEAM", "").equals("")) {
                        getTeamInfo(null, "addinfo");
                    }
                }
                return true;
            }
        };
        scene.attachChild(sName);
        scene.registerTouchArea(sName);
    }


    @Override
    public void onPopulateScene(Scene pScene, OnPopulateSceneCallback pOnPopulateSceneCallback) throws Exception {
        pOnPopulateSceneCallback.onPopulateSceneFinished();
    }


    private void makeText() {
        arrayText.add(new Text(95, arrayIcons.get(4).getY() + 12, fontMony, "9876543210.", getVertexBufferObjectManager()));
        //arrayText.get(0).setText("" + (int) G.preferences.getFloat("G_SPELL1", G.DEFULT_SPELL));
        arrayText.get(0).setText("" + (int) PrefSecure.getFloat("G_SPELL1", G.DEFULT_SPELL));
        scene.attachChild(getTextSprite(android.graphics.Color.RED, 24, "Max (5)", 150, arrayIcons.get(4).getY() + 6));

        arrayText.add(new Text(95, arrayIcons.get(5).getY() + 12, fontMony, "9876543210.", getVertexBufferObjectManager()));
        //arrayText.get(1).setText("" + (int) G.preferences.getFloat("G_SPELL2", G.DEFULT_SPELL));
        arrayText.get(1).setText("" + (int) PrefSecure.getFloat("G_SPELL2", G.DEFULT_SPELL));
        scene.attachChild(getTextSprite(android.graphics.Color.RED, 24, "Max (5)", 150, arrayIcons.get(5).getY() + 6));

        arrayText.add(new Text(95, arrayIcons.get(6).getY() + 12, fontMony, "9876543210.", getVertexBufferObjectManager()));
        //arrayText.get(2).setText("" + (int) G.preferences.getFloat("G_SPELL3", G.DEFULT_SPELL));
        arrayText.get(2).setText("" + (int) PrefSecure.getFloat("G_SPELL3", G.DEFULT_SPELL));
        scene.attachChild(getTextSprite(android.graphics.Color.RED, 24, "Max (5)", 150, arrayIcons.get(6).getY() + 6));

        arrayText.add(new Text(arrayIcons.get(4).getX() + 70, arrayIcons.get(4).getY() + 12, fontMony, "9876543210.", getVertexBufferObjectManager()));
        //arrayText.get(3).setText("" + Math.round((1.25f - G.preferences.getFloat("G_GUN", G.DEFULT_GUN) * 0.1f) * 100) / 100.0f);
        arrayText.get(3).setText("" + Math.round((1.25f - PrefSecure.getFloat("G_GUN", G.DEFULT_GUN) * 0.1f) * 100) / 100.0f);
        scene.attachChild(getTextSprite(android.graphics.Color.RED, 24, "Max (0.25)", arrayIcons.get(4).getX() + 145, arrayIcons.get(4).getY() + 4));

        arrayText.add(new Text(arrayIcons.get(5).getX() + 70, arrayIcons.get(5).getY() + 12, fontMony, "9876543210.", getVertexBufferObjectManager()));
        //arrayText.get(4).setText("" + Math.round((2.5f + G.preferences.getFloat("G_SPEED", G.DEFULT_SPEED) * 0.75f) * 100) / 100.0f);
        arrayText.get(4).setText("" + Math.round((2.5f + PrefSecure.getFloat("G_SPEED", G.DEFULT_SPEED) * 0.75f) * 100) / 100.0f);
        scene.attachChild(getTextSprite(android.graphics.Color.RED, 24, "Max (10)", arrayIcons.get(5).getX() + 145, arrayIcons.get(5).getY() + 4));

        arrayText.add(new Text(arrayIcons.get(6).getX() + 70, arrayIcons.get(6).getY() + 12, fontMony, "9876543210.", getVertexBufferObjectManager()));
        //arrayText.get(5).setText("" + (3000 - (int) (G.preferences.getFloat("G_RELIFE", G.DEFULT_RELIFE) * 180)));
        arrayText.get(5).setText("" + (3000 - (int) (PrefSecure.getFloat("G_RELIFE", G.DEFULT_RELIFE) * 180)));
        scene.attachChild(getTextSprite(android.graphics.Color.RED, 24, "Max (300)", arrayIcons.get(6).getX() + 145, arrayIcons.get(6).getY() + 4));

        arrayText.add(new Text(arrayIcons.get(7).getX() + 70, arrayIcons.get(7).getY() + 12, fontMony, "9876543210.", getVertexBufferObjectManager()));
        //arrayText.get(6).setText("" + (25 + (int) (G.preferences.getFloat("G_GRAB", G.DEFULT_GRAB) * 10)));
        arrayText.get(6).setText("" + (25 + (int) (PrefSecure.getFloat("G_GRAB", G.DEFULT_GRAB) * 10)));
        scene.attachChild(getTextSprite(android.graphics.Color.RED, 24, "Max (175)", arrayIcons.get(7).getX() + 145, arrayIcons.get(7).getY() + 4));

        arrayText.add(new Text(arrayIcons.get(8).getX() + 70, arrayIcons.get(8).getY() + 12, fontMony, "9876543210.", getVertexBufferObjectManager()));
        //arrayText.get(7).setText("" + (1 + (int) (G.preferences.getFloat("G_CINEMA", G.DEFULT_CINEMA))));
        arrayText.get(7).setText("" + (1 + (int) (PrefSecure.getFloat("G_CINEMA", G.DEFULT_CINEMA))));
        scene.attachChild(getTextSprite(android.graphics.Color.RED, 24, "Max (7)", arrayIcons.get(8).getX() + 125, arrayIcons.get(8).getY() + 4));

        arrayText.add(new Text(arrayIcons.get(9).getX() + 70, arrayIcons.get(9).getY() + 12, fontMony, "9876543210.", getVertexBufferObjectManager()));
        //arrayText.get(8).setText("" + (int) (G.preferences.getFloat("G_SPELLS", G.DEFULT_SPELLS)));
        arrayText.get(8).setText("" + (int) (PrefSecure.getFloat("G_SPELLS", G.DEFULT_SPELLS)));
        scene.attachChild(getTextSprite(android.graphics.Color.RED, 24, "Max (3)", arrayIcons.get(9).getX() + 125, arrayIcons.get(9).getY() + 4));
    }


    private void showScore() {
        //scene.attachChild(getTextSprite(android.graphics.Color.DKGRAY, 32, "" + G.preferences.getInt("KILL", 0), arrayIcons.get(0).getX() + 64, arrayIcons.get(0).getY() + 10));
        //scene.attachChild(getTextSprite(android.graphics.Color.DKGRAY, 32, "" + G.preferences.getInt("MONY", 0), arrayIcons.get(1).getX() + 64, arrayIcons.get(1).getY() + 10));
        //scene.attachChild(getTextSprite(android.graphics.Color.DKGRAY, 32, "" + G.preferences.getInt("HURT", 0), arrayIcons.get(2).getX() + 64, arrayIcons.get(2).getY() + 10));
        //scene.attachChild(getTextSprite(android.graphics.Color.DKGRAY, 32, "" + G.preferences.getInt("PLAY", 0), arrayIcons.get(3).getX() + 64, arrayIcons.get(3).getY() + 10));
        scene.attachChild(getTextSprite(android.graphics.Color.DKGRAY, 32, "" + PrefSecure.getInt("KILL", 0), arrayIcons.get(0).getX() + 64, arrayIcons.get(0).getY() + 10));
        scene.attachChild(getTextSprite(android.graphics.Color.DKGRAY, 32, "" + PrefSecure.getInt("MONY", 0), arrayIcons.get(1).getX() + 64, arrayIcons.get(1).getY() + 10));
        scene.attachChild(getTextSprite(android.graphics.Color.DKGRAY, 32, "" + PrefSecure.getInt("HURT", 0), arrayIcons.get(2).getX() + 64, arrayIcons.get(2).getY() + 10));
        scene.attachChild(getTextSprite(android.graphics.Color.DKGRAY, 32, "" + PrefSecure.getInt("PLAY", 0), arrayIcons.get(3).getX() + 64, arrayIcons.get(3).getY() + 10));
    }


    private void makeIcons() {
        arrayIcons.add(new AnimatedSprite(25, 413, rIcons, getVertexBufferObjectManager())); //KILL
        arrayIcons.add(new AnimatedSprite(arrayIcons.get(0).getX() + 138 + 62, 413, rIcons, getVertexBufferObjectManager())); //MONY
        arrayIcons.add(new AnimatedSprite(arrayIcons.get(1).getX() + 138 + 62, 413, rIcons, getVertexBufferObjectManager())); //HURT
        arrayIcons.add(new AnimatedSprite(arrayIcons.get(2).getX() + 138 + 62, 413, rIcons, getVertexBufferObjectManager())); //PLAY
        arrayIcons.add(new AnimatedSprite(250, 115, rIcons, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    //float index = G.preferences.getFloat("G_GUN", G.DEFULT_GUN);
                    float index = PrefSecure.getFloat("G_GUN", G.DEFULT_GUN);
                    if (index < 10) {
                        int price = 1;
                        float power = 0.1f;
                        price *= index + 1;
                        String txt = "" + Math.round(((1.25f - (index + 1) * power)) * 100) / 100.0;
                        showDialog("زمان سرد شدن تفنگ بعد از شلیک در حالت عادی", price, "G_GUN", G.DEFULT_GUN, arrayText.get(3), txt, true);
                    } else {
                        soundCant.play();
                        G.toast("به حداکثر ارتقا رسیده است", false);
                    }
                }
                return true;
            };
        }); //GUN
        arrayIcons.add(new AnimatedSprite(250, arrayIcons.get(4).getY() + 64 + 6, rIcons, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    //float index = G.preferences.getFloat("G_SPEED", G.DEFULT_SPEED);
                    float index = PrefSecure.getFloat("G_SPEED", G.DEFULT_SPEED);
                    if (index < 10) {
                        int price = 1;
                        float power = 0.75f;
                        price *= index + 1;
                        String txt = "" + Math.round(((2.5f + (index + 1) * power)) * 100) / 100.0;
                        showDialog("حداکثر سرعت دویدن", price, "G_SPEED", G.DEFULT_SPEED, arrayText.get(4), txt, true);
                    } else {
                        soundCant.play();
                        G.toast("به حداکثر ارتقا رسیده است", false);
                    }
                }
                return true;
            };
        }); //SPEED
        arrayIcons.add(new AnimatedSprite(250, arrayIcons.get(5).getY() + 64 + 6, rIcons, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    //float index = G.preferences.getFloat("G_RELIFE", G.DEFULT_RELIFE);
                    float index = PrefSecure.getFloat("G_RELIFE", G.DEFULT_RELIFE);
                    if (index < 15) {
                        int price = 1;
                        int power = 180;
                        price *= index + 1;
                        String txt = "" + (int) (3000 - (index + 1) * power);
                        showDialog("زمان انتظار پر شدن +1 به جون", price, "G_RELIFE", G.DEFULT_RELIFE, arrayText.get(5), txt, true);
                    } else {
                        soundCant.play();
                        G.toast("به حداکثر ارتقا رسیده است", false);
                    }
                }
                return true;
            };
        }); //RELIFE
        arrayIcons.add(new AnimatedSprite(250, arrayIcons.get(6).getY() + 64 + 6, rIcons, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    //float index = G.preferences.getFloat("G_GRAB", G.DEFULT_GRAB);
                    float index = PrefSecure.getFloat("G_GRAB", G.DEFULT_GRAB);
                    if (index < 15) {
                        int price = 1;
                        float power = 10;
                        price *= index + 1;
                        String txt = "" + (int) (25 + (index + 1) * power);
                        showDialog("حداکثر فاصله برای جذب سکه", price, "G_GRAB", G.DEFULT_GRAB, arrayText.get(6), txt, true);
                    } else {
                        soundCant.play();
                        G.toast("به حداکثر ارتقا رسیده است", false);
                    }
                }
                return true;
            };
        }); //GRAB
        arrayIcons.add(new AnimatedSprite(525, 115, rIcons, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    //float index = G.preferences.getFloat("G_CINEMA", G.DEFULT_CINEMA);
                    float index = PrefSecure.getFloat("G_CINEMA", G.DEFULT_CINEMA);
                    if (index < 6) {
                        int price = 8;
                        float power = 1;
                        // price *= index + 1;
                        String txt = "" + (int) (1 + (index + 1) * power);
                        showDialog("چند برابر شدن دریافت سکه بعد از دیدن ویدئو", price, "G_CINEMA", G.DEFULT_CINEMA, arrayText.get(7), txt, true);
                    } else {
                        soundCant.play();
                        G.toast("به حداکثر ارتقا رسیده است", false);
                    }
                }
                return true;
            };
        }); //CINEMA
        arrayIcons.add(new AnimatedSprite(25, arrayIcons.get(6).getY() + 64 + 6, rIcons, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    //float index = G.preferences.getFloat("G_SPELLS", G.DEFULT_SPELLS);
                    float index = PrefSecure.getFloat("G_SPELLS", G.DEFULT_SPELLS);
                    if (index < 3 && index > 0) {
                        int price = 5;
                        float power = 1;
                        //price *= (9 - index);
                        String txt = "" + (int) ((index + 1) * power);
                        showDialog("بعد از چندین بار جنگیدن باید قدرت ها را شارژ کنید", price, "G_SPELLS", G.DEFULT_SPELLS, arrayText.get(8), txt, false);
                    } else if (index == 0) {
                        showDialogADS();
                    } else {
                        soundCant.play();
                        G.toast("در حداکثر ارتقا قرار دارد", false);
                    }
                }
                return true;
            };
        }); //SPELLS
    }


    private void attachSpells() {
        AnimatedSprite spell_1 = new AnimatedSprite(25, 115, rSpell, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    //float index = G.preferences.getFloat("G_SPELL1", G.DEFULT_SPELL);
                    float index = PrefSecure.getFloat("G_SPELL1", G.DEFULT_SPELL);
                    if (index < 5) {
                        int price = 1;
                        float power = 1;
                        price *= index + 1;
                        String txt = "" + (int) ((index + 1) * power);
                        showDialog("تعداد استفاده از این قدرت پشت سرهم", price, "G_SPELL1", G.DEFULT_SPELL, arrayText.get(0), txt, true);
                    } else {
                        soundCant.play();
                        G.toast("به حداکثر ارتقا رسیده است", false);
                    }
                }
                return true;
            };
        };
        AnimatedSprite spell_2 = new AnimatedSprite(25, spell_1.getY() + 64 + 6, rSpell, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    //float index = G.preferences.getFloat("G_SPELL2", G.DEFULT_SPELL);
                    float index = PrefSecure.getFloat("G_SPELL2", G.DEFULT_SPELL);
                    if (index < 5) {
                        int price = 1;
                        float power = 1;
                        price *= index + 1;
                        String txt = "" + (int) ((index + 1) * power);
                        showDialog("تعداد استفاده از این قدرت پشت سرهم", price, "G_SPELL2", G.DEFULT_SPELL, arrayText.get(1), txt, true);
                    } else {
                        soundCant.play();
                        G.toast("به حداکثر ارتقا رسیده است", false);
                    }
                }
                return true;
            };
        };
        AnimatedSprite spell_3 = new AnimatedSprite(25, spell_2.getY() + 64 + 6, rSpell, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    //float index = G.preferences.getFloat("G_SPELL3", G.DEFULT_SPELL);
                    float index = PrefSecure.getFloat("G_SPELL3", G.DEFULT_SPELL);
                    if (index < 5) {
                        int price = 1;
                        float power = 1;
                        price *= index + 1;
                        String txt = "" + (int) ((index + 1) * power);
                        showDialog("تعداد استفاده از این قدرت پشت سرهم", price, "G_SPELL3", G.DEFULT_SPELL, arrayText.get(2), txt, true);
                    } else {
                        soundCant.play();
                        G.toast("به حداکثر ارتقا رسیده است", false);
                    }
                }
                return true;
            };
        };

        spell_1.stopAnimation(2);
        spell_2.stopAnimation(4);

        scene.attachChild(spell_1);
        scene.attachChild(spell_2);
        scene.attachChild(spell_3);
        scene.registerTouchArea(spell_1);
        scene.registerTouchArea(spell_2);
        scene.registerTouchArea(spell_3);

        arrayShine.add(new AnimatedSprite(spell_1.getX(), spell_1.getY(), rShine, getVertexBufferObjectManager()));
        arrayShine.add(new AnimatedSprite(spell_2.getX(), spell_2.getY(), rShine, getVertexBufferObjectManager()));
        arrayShine.add(new AnimatedSprite(spell_3.getX(), spell_3.getY(), rShine, getVertexBufferObjectManager()));
    }


    private void makeBaseScene() {
        scene = new Scene();

        Sprite background = new Sprite(0, 0, rSettingBackGround, getVertexBufferObjectManager());

        AnimatedSprite coin = new AnimatedSprite(25, 16, rCoin, getVertexBufferObjectManager());
        AnimatedSprite hero = new AnimatedSprite(670, 250, rHero, getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float pTouchAreaLocalX, float pTouchAreaLocalY) {
                if (pSceneTouchEvent.isActionUp()) {
                    G.sendGoogleEvent("Setting", "hero", "heroClick");

                    heroDialog();
                    return true;
                }
                return false;
            }
        };
        Sprite shadow = new Sprite(hero.getX() + 16, hero.getY() + hero.getHeight() - 25, 80, 35, rShadow, getVertexBufferObjectManager());
        level = new AnimatedSprite(hero.getX(), hero.getY() + hero.getHeight(), rLevel, getVertexBufferObjectManager());
        shadow.setAlpha(0.85f);
        hero.animate(100);
        coin.animate(100);

        //level.stopAnimation((int) (G.preferences.getInt("G_LEVEL", G.DEFULT_LEVEL) / 7.1f));
        level.stopAnimation((int) (PrefSecure.getInt("G_LEVEL", G.DEFULT_LEVEL) / 7.1f));

        hero.setFlippedHorizontal(true);
        scene.registerTouchArea(hero);
        scene.attachChild(background);
        scene.attachChild(shadow);
        scene.attachChild(hero);
        scene.attachChild(coin);
        scene.attachChild(level);

        txtMony = new Text(60, 12, fontMony_y, "9876543210", getVertexBufferObjectManager());
        //txtMony.setText("" + G.preferences.getInt("COIN", G.COIN_DEFULT));
        txtMony.setText("" + PrefSecure.getInt("COIN", G.COIN_DEFULT));
        scene.attachChild(txtMony);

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


    private ITextureRegion getRegion(final int color, final float size, final String text) {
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

        return mRegion;
    }


    private void showDialog(final String desc, final int price, final String key, final float defult, final Text textView, final String txt, final boolean canLevelUp) {
        soundPickup.play();
        G.HANDLER.post(new Runnable() {

            @SuppressLint("NewApi")
            @Override
            public void run() {
                final Dialog dialog = new Dialog(BaseActivitySettings.this);

                LinearLayout layout = new LinearLayout(BaseActivitySettings.this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(8, 8, 8, 8);
                G.setBackgroundDrawable(layout, G.getGradientDrawable("#FFFFFF", 12));

                TextView txtDesc = new TextView(BaseActivitySettings.this);
                DialogSettings(txtDesc);
                txtDesc.setTextSize(18);
                txtDesc.setText(desc);
                txtDesc.setTextColor(android.graphics.Color.parseColor("#1F3A93"));
                layout.addView(txtDesc);

                TextView txtUpgrade = new TextView(BaseActivitySettings.this);
                DialogSettings(txtUpgrade);
                G.setBackgroundDrawable(txtUpgrade, G.getGradientDrawable("#1E824C", 12));
                txtUpgrade.setText("ارتقاء به " + txt + "\n" + price + " سکه ");
                layout.addView(txtUpgrade);

                TextView txtCancel = new TextView(BaseActivitySettings.this);
                DialogSettings(txtCancel);
                G.setBackgroundDrawable(txtCancel, G.getGradientDrawable("#CF000F", 12));
                txtCancel.setText(" بیخیال ");
                layout.addView(txtCancel);

                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                //dialog.getWindow().setDimAmount(0.5f);
                dialog.setContentView(layout);
                dialog.setCancelable(true);

                txtUpgrade.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        //if (G.preferences.getInt("COIN", G.COIN_DEFULT) >= price) {
                        if (PrefSecure.getInt("COIN", G.COIN_DEFULT) >= price) {
                            soundUpgrade.play();
                            //txtMony.setText("" + (G.preferences.getInt("COIN", G.COIN_DEFULT) - price));
                            txtMony.setText("" + (PrefSecure.getInt("COIN", G.COIN_DEFULT) - price));
                            //editor.putInt("COIN", G.preferences.getInt("COIN", G.COIN_DEFULT) - price);
                            //editor.putInt("COIN", G.preferences.getInt("COIN", G.COIN_DEFULT) - price);
                            PrefSecure.put(editor, "COIN", PrefSecure.getInt("COIN", G.COIN_DEFULT) - price);

                            //editor.putFloat(key, G.preferences.getFloat(key, defult) + 1);
                            PrefSecure.put(editor, key, PrefSecure.getFloat(key, defult) + 1);
                            if (canLevelUp) {
                                //editor.putInt("G_LEVEL", G.preferences.getInt("G_LEVEL", G.DEFULT_LEVEL) + 1);
                                PrefSecure.put(editor, "G_LEVEL", PrefSecure.getInt("G_LEVEL", G.DEFULT_LEVEL) + 1);
                            }
                            //editor.commit();
                            textView.setText(txt);
                            //level.stopAnimation((int) (G.preferences.getInt("G_LEVEL", G.DEFULT_LEVEL) / 7.1f));
                            level.stopAnimation((int) (PrefSecure.getInt("G_LEVEL", G.DEFULT_LEVEL) / 7.1f));
                        } else {
                            G.toast("سکه کافی نمی باشد", false);
                            isAvaliabeTapsellADS(true, 3322);
                        }
                        dialog.dismiss();
                    }
                });

                txtCancel.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });
                /*
                layout.setOnClickListener(new OnClickListener() {
                
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });
                */
                try {
                    dialog.show();
                }
                catch (BadTokenException e) {
                    e.printStackTrace();
                }

                dialog.setOnDismissListener(new OnDismissListener() {

                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        //
                    }
                });
            }
        });
    }


    private void DialogSettings(View view) {
        int height = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48, BaseActivitySettings.this.getResources().getDisplayMetrics());
        view.setLayoutParams((new LayoutParams(LayoutParams.MATCH_PARENT, height)));
        ViewGroup.MarginLayoutParams viewParam = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        viewParam.setMargins(2, 2, 2, 2);

        ((TextView) view).setGravity(Gravity.CENTER);
        ((TextView) view).setTextColor(android.graphics.Color.parseColor("#FFFFFF"));
        ((TextView) view).setTypeface(Typeface.DEFAULT_BOLD);
        ((TextView) view).setTextSize(16);
    }


    private void heroDialog() {
        soundPickup.play();
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                final Dialog dialog = new Dialog(BaseActivitySettings.this);

                LinearLayout layout = new LinearLayout(BaseActivitySettings.this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(8, 8, 8, 8);
                G.setBackgroundDrawable(layout, G.getGradientDrawable("#FFFFFF", 12));

                TextView txtDesc = new TextView(BaseActivitySettings.this);
                txtDesc.setText(G.context.getResources().getString(R.string.heroDialog));
                txtDesc.setGravity(Gravity.CENTER);
                txtDesc.setTextColor(android.graphics.Color.parseColor("#CF000F"));
                txtDesc.setTypeface(Typeface.DEFAULT_BOLD);
                txtDesc.setTextSize(17);
                layout.addView(txtDesc);

                Button btnOk = new Button(BaseActivitySettings.this);
                DialogSettings(btnOk);
                G.setBackgroundDrawable(btnOk, G.getGradientDrawable("#4183D7", 17));
                btnOk.setText("حواسم هست ;)");
                layout.addView(btnOk);

                Button btnShowMsg = new Button(BaseActivitySettings.this);
                DialogSettings(btnShowMsg);
                G.setBackgroundDrawable(btnShowMsg, G.getGradientDrawable("#1E824C", 17));
                btnShowMsg.setText("نمایش پیام های دریافتی");
                layout.addView(btnShowMsg);

                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialog.setContentView(layout);
                dialog.setCancelable(true);

                try {
                    dialog.show();
                }
                catch (Exception e) {
                    e.printStackTrace();
                }

                btnShowMsg.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        G.sendGoogleEvent("Setting", "btnShowMsg", "getMsg()");

                        getMsg(dialog);
                    }
                });
                btnOk.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });
                layout.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });
            }
        });
    }


    private void getMsg(final Dialog dialog) {
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Response response = Jsoup.connect(G.server + "game" + G.php)
                                             .ignoreContentType(true)
                                             .userAgent("Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:25.0) Gecko/20100101 Firefox/25.0")
                                             .referrer("http://www.bing.com")
                                             .timeout(5000).followRedirects(true)
                                             .method(Method.POST)
                                             .data("action", "readmsg")
                                             .data("uuid", G.getUUID())
                                             .execute();

                    Document doc = response.parse();
                    if (doc.body().text().equals("null")) {
                        G.toast(" پیامی ندارید ", false);
                        dialog.dismiss();
                        return;
                    }

                    final JSONArray jsonArray = new JSONArray(doc.body().text());

                    G.HANDLER.post(new Runnable() {

                        @Override
                        public void run() {
                            dialog.dismiss();
                            dialogShowMsg(jsonArray);
                        }
                    });
                }
                catch (IOException e) {
                    G.toast("ارتباط برقرار نشد", false);
                }
                catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }


    private void delMsg(final Dialog dialog, final String id) {
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Response response = Jsoup.connect(G.server + "game" + G.php)
                                             .ignoreContentType(true)
                                             .userAgent("Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:25.0) Gecko/20100101 Firefox/25.0")
                                             .referrer("http://www.bing.com")
                                             .timeout(5000).followRedirects(true)
                                             .method(Method.POST)
                                             .data("action", "delmsg")
                                             .data("id", id)
                                             .execute();

                    Document doc = response.parse();

                    if (doc.body().text().equals("1")) {
                        G.toast(" حذف شد ", false);
                        dialog.dismiss();
                    } else if (doc.body().text().equals("0")) {
                        G.toast(" حذف پیام با خطا مواجه شد ", true);
                    }
                }
                catch (IOException e) {
                    G.toast("ارتباط برقرار نشد", false);
                }
            }
        }).start();
    }


    private void dialogShowMsg(final JSONArray jsonArray) {
        final Dialog dialog = new Dialog(BaseActivitySettings.this);

        ScrollView scroll = new ScrollView(BaseActivitySettings.this);

        LinearLayout layout = new LinearLayout(BaseActivitySettings.this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(8, 8, 8, 8);
        G.setBackgroundDrawable(layout, G.getGradientDrawable("#FFFFFF", 12));

        final ArrayList<LinearLayout> lytMsg = new ArrayList<LinearLayout>();
        for (int i = 0; i < jsonArray.length(); i++) {
            lytMsg.add((LinearLayout) G.inflater.inflate(R.layout.dialog_msg, null));
            try {
                ((TextView) lytMsg.get(i).findViewById(R.id.txtDialogShowMsgName)).setText("  " + jsonArray.getJSONObject(i).getString("from") + "  ");
                ((TextView) lytMsg.get(i).findViewById(R.id.txtDialogShowMsgTime)).setText("  " + jsonArray.getJSONObject(i).getString("time") + "  ");
                ((TextView) lytMsg.get(i).findViewById(R.id.txtDialogShowMsgText)).setText(jsonArray.getJSONObject(i).getString("text"));
                ((TextView) lytMsg.get(i).findViewById(R.id.txtDialogShowMsgDelete)).setText(" حذف ");
                ((TextView) lytMsg.get(i).findViewById(R.id.txtDialogShowMsgDelete)).setTag(jsonArray.getJSONObject(i).getString("id"));
            }
            catch (JSONException e) {
                e.printStackTrace();
            }

            layout.addView(lytMsg.get(i));
        }

        for (final LinearLayout lyt: lytMsg) {
            G.setBackgroundDrawable(lyt.findViewById(R.id.txtDialogShowMsgName), G.getGradientDrawable("#446CB3", 12));
            G.setBackgroundDrawable(lyt.findViewById(R.id.txtDialogShowMsgTime), G.getGradientDrawable("#1E824C", 12));
            G.setBackgroundDrawable(lyt.findViewById(R.id.txtDialogShowMsgDelete), G.getGradientDrawable("#CF000F", 12));
            G.setBackgroundDrawable(lyt.findViewById(R.id.txtDialogShowMsgText), G.getGradientDrawable("#22313F", 12));

            lyt.findViewById(R.id.txtDialogShowMsgName).setOnClickListener(new OnClickListener() {

                @Override
                public void onClick(View view) {
                    try {
                        new M().dialogUser(BaseActivitySettings.this, jsonArray.getJSONObject(lytMsg.indexOf(lyt)).getString("from"));
                    }
                    catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });

            lyt.findViewById(R.id.txtDialogShowMsgDelete).setOnClickListener(new OnClickListener() {

                @Override
                public void onClick(View view) {
                    try {
                        delMsg(dialog, "" + view.getTag());
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }

        scroll.addView(layout);
        //dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setContentView(scroll);
        dialog.setCancelable(true);
        try {
            dialog.show();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void getNameDialog(final Sprite sName) {
        soundPickup.play();
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                final Dialog dialog = new Dialog(BaseActivitySettings.this);

                // dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialog.setContentView(R.layout.dialog_user_profile);
                dialog.setCancelable(true);

                LinearLayout layout = (LinearLayout) dialog.findViewById(R.id.lytDialogBk);
                G.setBackgroundDrawable(layout, G.getGradientDrawable("#FFFFFF", 12));
                layout.setPadding(8, 8, 8, 8);

                imgAvatar = (ImageView) dialog.findViewById(R.id.imgDialogAvatar);
                final EditText edtName = (EditText) dialog.findViewById(R.id.edtDialogName);
                TextView submitName = (TextView) dialog.findViewById(R.id.txtDialogNameSubmit);
                final EditText edtTeam = (EditText) dialog.findViewById(R.id.edtDialogTeam);
                final TextView submitTeam = (TextView) dialog.findViewById(R.id.txtDialogTeamSubmic);
                final EditText edtDesc = (EditText) dialog.findViewById(R.id.edtDialogDesc);
                TextView submitDesc = (TextView) dialog.findViewById(R.id.txtDialogDecSubmit);
                TextView txtRule = (TextView) dialog.findViewById(R.id.txtDialogRule);

                edtName.setTextColor(android.graphics.Color.CYAN);

                textFilter(edtName);
                textFilter(edtTeam);

                //if (G.preferences.getString("IMG", "").equals("")) {
                if (PrefSecure.getString("IMG", "").equals("")) {
                    imgAvatar.setImageResource(R.drawable.ic_launcher);
                } else {
                    //Glide.with(BaseActivitySettings.this).load(G.preferences.getString("IMG", "")).into(imgAvatar);
                    Glide.with(BaseActivitySettings.this).load(PrefSecure.getString("IMG", "")).into(imgAvatar);
                }

                //edtName.setHint((G.preferences.getString("NAME", "").equals("")) ? "نام شما" : G.preferences.getString("NAME", ""));
                //edtDesc.setText((G.preferences.getString("DESC", "").equals("")) ? "" : G.preferences.getString("DESC", ""));
                edtName.setHint((PrefSecure.getString("NAME", "").equals("")) ? "نام شما" : PrefSecure.getString("NAME", ""));
                edtDesc.setText((PrefSecure.getString("DESC", "").equals("")) ? "" : PrefSecure.getString("DESC", ""));

                //submitName.setText((G.preferences.getString("NAME", "").equals("")) ? "ثبت نام" : "تغییر نام");
                //submitDesc.setText((G.preferences.getString("DESC", "").equals("")) ? "ثبت شعار" : "تغییر شعار");
                submitName.setText((PrefSecure.getString("NAME", "").equals("")) ? "ثبت نام" : "تغییر نام");
                submitDesc.setText((PrefSecure.getString("DESC", "").equals("")) ? "ثبت شعار" : "تغییر شعار");

                //if (G.preferences.getBoolean("LEADER", false)) {
                if (PrefSecure.getBoolean("LEADER", false)) {
                    //submitTeam.setText((G.preferences.getString("TEAM", "").equals("")) ? "ثبت تیم" : "تغییر نام تیم");
                    //edtTeam.setHint((G.preferences.getString("TEAM", "").equals("")) ? "یک تیم بسازید با وارد تیم شوید" : G.preferences.getString("TEAM", ""));
                    submitTeam.setText((PrefSecure.getString("TEAM", "").equals("")) ? "ثبت تیم" : "تغییر نام تیم");
                    edtTeam.setHint((PrefSecure.getString("TEAM", "").equals("")) ? "یک تیم بسازید با وارد تیم شوید" : PrefSecure.getString("TEAM", ""));
                } else {
                    //submitTeam.setText((G.preferences.getString("TEAM", "").equals("")) ? "ثبت تیم" : "خروج از تیم");
                    //edtTeam.setHint((G.preferences.getString("TEAM", "").equals("")) ? "یک تیم بسازید با وارد تیم شوید" : G.preferences.getString("TEAM", "شما عضو تیم هستید"));
                    submitTeam.setText((PrefSecure.getString("TEAM", "").equals("")) ? "ثبت تیم" : "خروج از تیم");
                    edtTeam.setHint((PrefSecure.getString("TEAM", "").equals("")) ? "یک تیم بسازید با وارد تیم شوید" : PrefSecure.getString("TEAM", "شما عضو تیم هستید"));
                    //if ( !G.preferences.getString("INFO", "").equals("") && (G.preferences.getString("TEAM", "").equals(""))) {
                    if ( !PrefSecure.getString("INFO", "").equals("") && (PrefSecure.getString("TEAM", "").equals(""))) {
                        //edtTeam.setText("شما از تیم " + G.preferences.getString("INFO", "") + " درخواست دارید");
                        edtTeam.setText("شما از تیم " + PrefSecure.getString("INFO", "") + " درخواست دارید");
                        submitTeam.setText("قبول تیم");
                    }
                }

                String rule = "<h6>◆ برای ساخت تیم باید 2500 دشمن نابود کرده باشد و همچنین در لحظه ساخت تیم نیاز است لول 10 باشید </h6>"
                        + "<h6>◆ بعد از ساخت تیم شما لیدر آن تیم می باشید و میتواند سایر بازیکنان را دعوت کنید</h6>"
                        //    + "<h6>◆ برای عضو شدن در سایر تیم ها درخواست عضویت بفرستید در صورت تایید لیدرها وارد تیم می شوید</h6>"
                        + "<h6>◆ ظرفیت هر تیم 5 نفر است و هر بازیکن تنها میتواند در یک تیم باشد</h6>";
                txtRule.setText(Html.fromHtml(rule));

                edtName.setTextColor(android.graphics.Color.parseColor("#4183D7"));
                edtTeam.setTextColor(android.graphics.Color.parseColor("#019875"));
                edtDesc.setTextColor(android.graphics.Color.parseColor("#F9690E"));

                G.setBackgroundDrawable(submitName, G.getGradientDrawable("#4183D7", 17));
                G.setBackgroundDrawable(submitTeam, G.getGradientDrawable("#4183D7", 17));
                G.setBackgroundDrawable(submitDesc, G.getGradientDrawable("#4183D7", 17));

                submitName.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        if (edtName.getText().length() >= 2) {
                            chekName(edtName.getText().toString(), dialog, sName);
                        } else {
                            G.toast("اسم شما باید حروف بیشتری داشته باشد", true);
                        }
                    }
                });

                submitTeam.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        if (submitTeam.getText().toString().equals("قبول تیم")) {
                            getTeamInfo(dialog, "acceptteam");
                        } else if (submitTeam.getText().toString().equals("خروج از تیم")) {
                            leaveTeam(dialog);
                        } else {
                            // if (((int) (G.preferences.getInt("G_LEVEL", G.DEFULT_LEVEL) / 7.1f)) == 10 && G.preferences.getInt("KILL", 0) > 2500) {
                            //if (G.preferences.getBoolean("LEADER", false) || G.preferences.getString("TEAM", "").equals("")) {
                            if (((int) (PrefSecure.getInt("G_LEVEL", G.DEFULT_LEVEL) / 7.1f)) == 10 && PrefSecure.getInt("KILL", 0) > 2500) {
                                if (PrefSecure.getBoolean("LEADER", false) || PrefSecure.getString("TEAM", "").equals("")) {
                                    if (edtTeam.getText().length() >= 3) {
                                        teamToServer(dialog, edtTeam.getText().toString());
                                    } else {
                                        G.toast("اسم تیم باید حروف بیشتری داشته باشد", true);
                                    }
                                } else {
                                    G.toast("شما در تیم دیگری عضو هستید !", true);
                                }
                            } else {
                                G.toast("شرایط ساخت تیم را ندارید ؛ ولی میتوانید عضو دیگر تیم ها شوید", true);
                            }
                        }
                    }
                });

                submitDesc.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        descToServer(dialog, edtDesc.getText().toString());
                    }
                });

                imgAvatar.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        Intent i = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        startActivityForResult(i, 200);
                    }
                });

                layout.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });

                try {
                    dialog.show();
                }
                catch (BadTokenException e) {
                    e.printStackTrace();
                }
            }
        });
    }


    private void textFilter(final EditText edt) {
        edt.setFilters(new InputFilter[]{ new InputFilter() {

            @Override
            public CharSequence filter(CharSequence src, int start, int end, Spanned dst, int dstart, int dend) {
                if (src.equals("")) { // for backspace
                    return src;
                }
                if ( !src.toString().matches(" ") && edt.getText().length() < 12) {
                    return src;
                }
                return "";
            }
        }
        });
    }


    private void chekName(final String name, final Dialog dialog, final Sprite sName) {
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Response response = Jsoup.connect(G.server + "game" + G.php)
                                             .ignoreContentType(true)
                                             .userAgent("Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:25.0) Gecko/20100101 Firefox/25.0")
                                             .referrer("http://www.bing.com")
                                             .timeout(5000).followRedirects(true)
                                             .method(Method.POST)
                                             .data("action", "name")
                                             .data("uuid", G.getUUID())
                                             .data("name", name)
                                             .execute();

                    Document doc = response.parse();
                    Log.i("NAME", "" + doc.body().text());
                    if (doc.body().text().equals("1")) {
                        //editor.putString("NAME", name);
                        //editor.commit();
                        PrefSecure.put(editor, "NAME", name);
                        dialog.dismiss();
                        newTextName(sName);
                        G.toast("ثبت شد", true);
                    } else if (doc.body().text().equals("0")) {
                        G.toast("ثبت این نام ممکن نیست", true);

                        G.sendGoogleEvent("Setting", "NameRegister", "Can`t Reg name : " + name);
                    }
                }
                catch (IOException e) {
                    G.toast("ارتباط برقرار نشد", false);
                }
            }
        }).start();
    }


    private void descToServer(final Dialog dialog, final String desc) {
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Response response = Jsoup.connect(G.server + "game" + G.php)
                                             .ignoreContentType(true)
                                             .userAgent("Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:25.0) Gecko/20100101 Firefox/25.0")
                                             .referrer("http://www.bing.com")
                                             .timeout(5000).followRedirects(true)
                                             .method(Method.POST)
                                             .data("action", "desc")
                                             .data("uuid", G.getUUID())
                                             .data("desc", desc)
                                             .execute();

                    Document doc = response.parse();
                    Log.i("DESC", "" + doc.body().text());
                    if (doc.body().text().equals("1")) {
                        //editor.putString("DESC", desc);
                        //editor.commit();
                        PrefSecure.put(editor, "DESC", desc);
                        dialog.dismiss();
                        G.toast("ثبت شد", true);
                    } else if (doc.body().text().equals("0")) {
                        G.toast("خطا در ثبت شعار", true);
                    }
                }
                catch (IOException e) {
                    G.toast("ارتباط برقرار نشد", false);
                }
            }
        }).start();
    }


    private void teamToServer(final Dialog dialog, final String team) {
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Response response = Jsoup.connect(G.server + "game" + G.php)
                                             .ignoreContentType(true)
                                             .userAgent("Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:25.0) Gecko/20100101 Firefox/25.0")
                                             .referrer("http://www.bing.com")
                                             .timeout(5000).followRedirects(true)
                                             .method(Method.POST)
                                             .data("action", "team")
                                             .data("uuid", G.getUUID())
                                             .data("team", team)
                                             .execute();

                    Document doc = response.parse();
                    Log.i("TEAM", "" + doc.body().text());
                    if (doc.body().text().equals("1")) {
                        //editor.putString("TEAM", team);
                        //editor.putBoolean("LEADER", true);
                        //editor.commit();
                        PrefSecure.put(editor, "TEAM", team);
                        PrefSecure.put(editor, "LEADER", true);
                        dialog.dismiss();
                        G.toast("ثبت شد", true);
                    } else if (doc.body().text().equals("0")) {
                        G.toast("ثبت این تیم ممکن نیست", true);
                    } else if (doc.body().text().equals("2")) {
                        //editor.putString("TEAM", team);
                        //editor.putBoolean("LEADER", true);
                        //editor.commit();
                        PrefSecure.put(editor, "TEAM", team);
                        PrefSecure.put(editor, "LEADER", true);
                        dialog.dismiss();
                        G.toast("اسم تیم تغییر کرد", true);
                    } else if (doc.body().text().equals("3")) {
                        G.toast("شما عضو تیم هستید و نمیتوانید تیم بسازید", true);
                    }
                }
                catch (IOException e) {
                    G.toast("ارتباط برقرار نشد", false);
                }
            }
        }).start();
    }


    private void getTeamInfo(final Dialog dialog, final String action) {
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Response response = Jsoup.connect(G.server + "game" + G.php)
                                             .ignoreContentType(true)
                                             .userAgent("Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:25.0) Gecko/20100101 Firefox/25.0")
                                             .referrer("http://www.bing.com")
                                             .timeout(5000).followRedirects(true)
                                             .method(Method.POST)
                                             .data("action", action)
                                             .data("uuid", G.getUUID())
                                             //.data("team", G.preferences.getString("INFO", ""))
                                             .data("team", PrefSecure.getString("INFO", ""))
                                             .execute();

                    Document doc = response.parse();

                    Log.i("INFO", doc.body().text());
                    if (doc.body().text().length() <= 12 && doc.body().text().length() >= 3) {
                        //editor.putString("INFO", doc.body().text());
                        //editor.commit();
                        PrefSecure.put(editor, "INFO", doc.body().text());
                    } else if (doc.body().text().equals("1")) {
                        //editor.remove("INFO");
                        //editor.putString("TEAM", G.preferences.getString("INFO", ""));
                        //editor.commit();
                        PrefSecure.remove(editor, "INFO");
                        PrefSecure.put(editor, "TEAM", PrefSecure.getString("INFO", ""));
                        G.toast("عضو تیم شدید", true);
                        dialog.dismiss();
                    } else if (doc.body().text().equals("2")) {
                        G.toast("ظرفیت تیم قبلا تکمیل شده", true);
                        //editor.remove("INFO");
                        //editor.remove("TEAM");
                        //editor.commit();
                        PrefSecure.remove(editor, "INFO");
                        PrefSecure.remove(editor, "TEAM");
                        dialog.dismiss();
                    }

                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }


    private void leaveTeam(final Dialog dialog) {
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Response response = Jsoup.connect(G.server + "game" + G.php)
                                             .ignoreContentType(true)
                                             .userAgent("Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:25.0) Gecko/20100101 Firefox/25.0")
                                             .referrer("http://www.bing.com")
                                             .timeout(5000).followRedirects(true)
                                             .method(Method.POST)
                                             .data("action", "leave")
                                             .data("uuid", G.getUUID())
                                             .execute();

                    Document doc = response.parse();

                    if (doc.body().text().equals("1")) {
                        G.toast("از تیم خارج شدید", true);
                        //editor.remove("INFO");
                        //editor.remove("TEAM");
                        //editor.commit();
                        PrefSecure.remove(editor, "INFO");
                        PrefSecure.remove(editor, "TEAM");
                        dialog.dismiss();
                    } else if (doc.body().text().equals("2")) {
                        G.toast("عملیات خروج انجام نشد", true);
                    }

                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }


    private void newTextName(final Sprite sName) {
        mEngine.runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                scene.detachChild(sName);
                scene.unregisterTouchArea(sName);
                try {
                    sName.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
        textName();
    }


    private void showDialogADS() {
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {

                final Dialog dialog = new Dialog(BaseActivitySettings.this);

                LinearLayout layout = new LinearLayout(BaseActivitySettings.this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(8, 8, 8, 8);
                G.setBackgroundDrawable(layout, G.getGradientDrawable("#FFFFFF", 12));

                TextView txtName = new TextView(BaseActivitySettings.this);
                txtName.setText("شارژ قدرت ها صفر شده ؛ امکان خرید با قیمت سابق وجود ممکن نیست");
                txtName.setGravity(Gravity.CENTER);
                txtName.setTextColor(android.graphics.Color.parseColor("#CF000F"));
                txtName.setTypeface(Typeface.DEFAULT_BOLD);
                txtName.setTextSize(17);
                layout.addView(txtName);

                TextView btnShow = new TextView(BaseActivitySettings.this);
                DialogSettings(btnShow);
                G.setBackgroundDrawable(btnShow, G.getGradientDrawable("#4183D7", 12));
                btnShow.setText(" ویدئو ببینید ");
                btnShow.setTextColor(android.graphics.Color.parseColor("#FFFFFF"));
                layout.addView(btnShow);

                TextView btnCost = new TextView(BaseActivitySettings.this);
                DialogSettings(btnCost);
                G.setBackgroundDrawable(btnCost, G.getGradientDrawable("#1E824C", 12));
                btnCost.setText(" پرداخت 60 سکه ");
                layout.addView(btnCost);

                btnCost.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        //if (G.preferences.getInt("COIN", 0) >= 60) {
                        if (PrefSecure.getInt("COIN", 0) >= 60) {
                            dialog.dismiss();
                            //editor.putInt("COIN", G.preferences.getInt("COIN", G.COIN_DEFULT) - 60);
                            //editor.putFloat("G_SPELLS", 1);
                            //editor.commit();
                            PrefSecure.put(editor, "COIN", PrefSecure.getInt("COIN", G.COIN_DEFULT) - 60);
                            PrefSecure.put(editor, "G_SPELLS", 1);
                            G.toast("قدرت ها یکبار شارژ شدند", true);
                            arrayText.get(8).setText("1");
                        } else {
                            G.toast("سکه کافی نیست !", false);
                        }
                    }
                });

                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialog.setContentView(layout);
                dialog.setCancelable(true);

                layout.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        isAvaliabeTapsellADS(true, 3321);
                        dialog.dismiss();
                    }
                });

                try {
                    dialog.show();
                }
                catch (BadTokenException e) {
                    e.printStackTrace();
                }
            }
        });
    }


    private void isAvaliabeTapsellADS(final boolean play, final int code) {
        DeveloperInterface.getInstance(getApplicationContext()).checkCtaAvailability(
                getApplicationContext(), DeveloperInterface.DEFAULT_MIN_AWARD,
                DeveloperInterface.VideoPlay_TYPE, new CheckCtaAvailabilityResponseHandler() {

                    @Override
                    public void onResponse(Boolean isConnected, Boolean isAvailable) {
                        //  System.err.println(isConnected + " " + isAvailable);
                        Log.d("tpsl", isConnected + " " + isAvailable);
                        if (isConnected) {
                            if (isAvailable) {
                                //return 1
                                if (play) {
                                    showVideo(code);
                                }
                            } else {
                                G.sendGoogleEvent("Setting", "isAvailableADS", "NO");

                                G.toast("ویدئو موجود نمی باشد", true);
                            }
                        } else {
                            G.toast("ارتباط برقرار نشد !", true);
                        }
                    }
                });
    }


    private void showVideo(int requestCode) {
        G.sendGoogleEvent("Setting", "showVideo", "showVideo()");

        //arg2 : null = no limit for ad price , -2 : for test
        //arg3 : skip + no skip + null = any thing (no limited)
        DeveloperInterface.getInstance(getApplicationContext()).showNewVideo(this,
                requestCode,
                DeveloperInterface.DEFAULT_MIN_AWARD,
                DeveloperInterface.VideoPlay_TYPE);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        try {
            if (requestCode == DeveloperInterface.TAPSELL_DIRECT_ADD_REQUEST_CODE) {
                Log.i("tpsl", "requestCode : " + requestCode);
                Log.i("tpsl", "msg_0 : " + data.hasExtra(DeveloperInterface.TAPSELL_DIRECT_CONNECTED_RESPONSE));
                Log.i("tpsl", "msg_1 : " + data.hasExtra(DeveloperInterface.TAPSELL_DIRECT_AVAILABLE_RESPONSE));
                Log.i("tpsl", "msg_2 : " + data.hasExtra(DeveloperInterface.TAPSELL_DIRECT_AWARD_RESPONSE));
                Log.i("tpsl", "msg_3 : " + data.getBooleanExtra(DeveloperInterface.TAPSELL_DIRECT_CONNECTED_RESPONSE, false));
                Log.i("tpsl", "msg_4 : " + data.getBooleanExtra(DeveloperInterface.TAPSELL_DIRECT_AVAILABLE_RESPONSE, false));
                Log.i("tpsl", "msg_5 : " + data.getIntExtra(DeveloperInterface.TAPSELL_DIRECT_AWARD_RESPONSE, -1));

            } else if (requestCode == 3321) {
                int price = data.getIntExtra(DeveloperInterface.TAPSELL_DIRECT_AWARD_RESPONSE, -1);
                if (price > 0) {
                    //editor.putFloat("G_SPELLS", 1);
                    //editor.commit();
                    PrefSecure.put(editor, "G_SPELLS", 1);
                    G.toast("قدرت ها یکبار شارژ شدند", true);
                    arrayText.get(8).setText("1");
                } else {
                    G.toast("ویدئو رو باید کامل ببینید", true);
                }

            } else if (requestCode == 3322) {
                int price = data.getIntExtra(DeveloperInterface.TAPSELL_DIRECT_AWARD_RESPONSE, -1);

                if (price > 0) {
                    //price = 8 * (1 + (int) (G.preferences.getFloat("G_CINEMA", G.DEFULT_CINEMA)));
                    price = 8 * (1 + (int) (PrefSecure.getFloat("G_CINEMA", G.DEFULT_CINEMA)));

                    //txtMony.setText("" + G.preferences.getInt("COIN", G.COIN_DEFULT) + price);
                    txtMony.setText("" + PrefSecure.getInt("COIN", G.COIN_DEFULT) + price);

                    //editor.putInt("COIN", G.preferences.getInt("COIN", G.COIN_DEFULT) + price);
                    //editor.putInt("MONY", G.preferences.getInt("MONY", 0) + price);
                    //editor.commit();
                    PrefSecure.put(editor, "COIN", PrefSecure.getInt("COIN", G.COIN_DEFULT) + price);
                    PrefSecure.put(editor, "MONY", PrefSecure.getInt("MONY", 0) + price);
                    G.toast(price + " سکه اضافه شد ", true);
                } else {
                    G.toast("ویدئو رو باید کامل ببینید", true);
                }
            } else if (requestCode == 200) {
                resultForAvatar(data);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void resultForAvatar(Intent data) {
        if (data != null) {
            String fileName = data.getDataString();
            File resultFile = null;

            if (fileName.contains("file:///")) {
                resultFile = new File(data.getDataString().replace("file:///", ""));
            } else if (fileName.contains("content://")) {
                resultFile = new File(getRealPathFromUri(getApplicationContext(), data.getData()));
            }

            if (resultFile.length() > 1048576) {
                G.toast("حجم فايل نبايد بيشتر از يک مگابايت باشد", true);
            } else {
                Glide.with(BaseActivitySettings.this).load(resultFile.getAbsolutePath()).into(imgAvatar);
                new Uploader(null, null).upload(BaseActivitySettings.this, resultFile);
            }
        }
    }


    public static String getRealPathFromUri(Context context, Uri contentUri) {
        Cursor cursor = null;
        try {
            String[] proj = { MediaStore.Images.Media.DATA };
            cursor = context.getContentResolver().query(contentUri, proj, null, null, null);
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            return cursor.getString(column_index);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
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
