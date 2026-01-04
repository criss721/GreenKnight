package com.freestyler.greenknight.criss;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import org.andengine.audio.music.Music;
import org.andengine.audio.music.MusicFactory;
import org.andengine.audio.sound.Sound;
import org.andengine.audio.sound.SoundFactory;
import org.andengine.engine.camera.Camera;
import org.andengine.engine.options.EngineOptions;
import org.andengine.engine.options.ScreenOrientation;
import org.andengine.engine.options.resolutionpolicy.RatioResolutionPolicy;
import org.andengine.entity.modifier.LoopEntityModifier;
import org.andengine.entity.modifier.PathModifier;
import org.andengine.entity.modifier.PathModifier.Path;
import org.andengine.entity.scene.IOnSceneTouchListener;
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
import org.andengine.opengl.texture.atlas.bitmap.source.IBitmapTextureAtlasSource;
import org.andengine.opengl.texture.atlas.buildable.builder.BlackPawnTextureAtlasBuilder;
import org.andengine.opengl.texture.atlas.buildable.builder.ITextureAtlasBuilder.TextureAtlasBuilderException;
import org.andengine.opengl.texture.region.ITextureRegion;
import org.andengine.opengl.texture.region.ITiledTextureRegion;
import org.andengine.ui.activity.BaseGameActivity;
import org.andengine.util.color.Color;
import org.andengine.util.modifier.ease.EaseSineInOut;
import org.jsoup.Connection.Method;
import org.jsoup.Connection.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import com.freestyler.greenknight.criss.CurrentTimeMillis.DataRecived;
import com.google.analytics.tracking.android.EasyTracker;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.WindowManager.BadTokenException;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import ir.tapsell.tapsellvideosdk.developer.CheckCtaAvailabilityResponseHandler;
import ir.tapsell.tapsellvideosdk.developer.DeveloperInterface;
import utils.IabHelper;
import utils.IabResult;
import utils.Inventory;
import utils.Purchase;


/**
 * @author Javad
 * Oct 23, 2016 3:31:31 PM
 */
public class BaseActivityMenu extends BaseGameActivity {

    public String                                  SKU_PREMIUM       = "coin_0";
    public boolean                                 mIsPremium        = false;
    public final int                               RC_REQUEST        = 10101;
    public IabHelper.OnIabPurchaseFinishedListener onPurchaseFinishedListener;
    public IabHelper.OnConsumeFinishedListener     mConsumeFinishedListener;
    // ===========================================================
    // GreenKnight
    // ===========================================================
    private static final int                       WIDTH             = 800;
    private static final int                       HEIGHT            = 480;
    public Scene                                   scene;

    public ITiledTextureRegion                     rbirdFlay, rFlag, rFlagPlace, rRoad, rStars, rAttention, rCoin, rStar;
    private ITextureRegion                         rMenuMap;

    private SharedPreferences.Editor               editor;
    public int                                     levelLoad         = 1;
    public int                                     mode              = 1;
    private boolean                                canClick          = true;

    private StrokeFont                             fontMenuMony;

    private CurrentTimeMillis                      myTimeMillisClass = new CurrentTimeMillis();
    private ArrayList<AnimatedSprite>              arrayStars        = new ArrayList<AnimatedSprite>();
    private AnimatedSprite                         attention, note;
    private boolean                                dialogCanShow     = true;
    private boolean                                threadCanWork     = true;
    private boolean                                processCanWork    = true;

    private Text                                   txtMenuMony;

    private Music                                  musicMenu;
    public Sound                                   soundFlag, soundCant, soundOpenLevel, soundOpenSetting, soundOpenlist, soundMony, soundStar;

    private boolean                                canResumeTapsell  = false;


    private void processIAB() {
        final IabHelper.QueryInventoryFinishedListener onInventoryFinishedListener = new IabHelper.QueryInventoryFinishedListener() {

            @Override
            public void onQueryInventoryFinished(IabResult result, Inventory inventory) {
                Log.d(IABHelper.TAG, "Query inventory finished.");
                if (result.isFailure()) {
                    Log.d(IABHelper.TAG, "Failed to query inventory: " + result);
                    if (result.getResponse() == -1003) {
                        G.toast("لامصب اختلاس میکنی !", true);
                    }
                    return;
                } else {
                    Log.d(IABHelper.TAG, "Query inventory was successful.");
                    mIsPremium = inventory.hasPurchase(SKU_PREMIUM);
                    if (mIsPremium) {
                        IABHelper.helper.consumeAsync(inventory.getPurchase(SKU_PREMIUM), mConsumeFinishedListener);
                    }
                    Log.d(IABHelper.TAG, "User is " + (mIsPremium ? "PREMIUM" : "NOT PREMIUM"));
                }
                Log.d(IABHelper.TAG, "Initial inventory query finished; enabling main UI.");
            }
        };

        onPurchaseFinishedListener = new IabHelper.OnIabPurchaseFinishedListener() {

            @Override
            public void onIabPurchaseFinished(IabResult result, Purchase purchase) {
                if (result.isFailure()) {
                    Log.d(IABHelper.TAG, "Error purchasing: " + result);
                    if (result.getResponse() == -1003) {
                        G.toast("بابا از خر شیطون بیا پایین", true);
                    }
                    if (result.getResponse() == 7) {
                        IABHelper.helper.queryInventoryAsync(onInventoryFinishedListener);
                        G.toast("بررسی صحت پرداخت", false);
                    }
                    return;
                } else if (purchase.getSku().equals(SKU_PREMIUM)) {
                    IABHelper.helper.queryInventoryAsync(onInventoryFinishedListener);
                    G.toast("بررسی صحت پرداخت", false);
                }
            }
        };

        mConsumeFinishedListener = new IabHelper.OnConsumeFinishedListener() {

            @Override
            public void onConsumeFinished(Purchase purchase, IabResult result) {
                Log.e("HK", "3");
                if (result.isSuccess()) {
                    G.toast("افزایش سکه با موفقیت انجام شد", true);
                    manageConsumeCoin(purchase.getSku());
                } else {
                    G.toast("مشکلی در روند کار پیش آمده", true);
                }
            }
        };
        IABHelper.isUserPermium(BaseActivityMenu.this, onInventoryFinishedListener);
    }


    private void manageConsumeCoin(String sku) {
        int coin = 0;
        if (sku.equals("coin_1")) {
            coin = 450;
        } else if (sku.equals("coin_2")) {
            coin = 1000;
        } else if (sku.equals("coin_5")) {
            coin = 3000;
        } else if (sku.equals("coin_7")) {
            coin = 4500;
        } else if (sku.equals("coin_10")) {
            coin = 6500;
        } else if (sku.equals("coin_15")) {
            coin = 10000;
        } else if (sku.equals("coin_20")) {
            coin = 14000;
        } else if (sku.equals("coin_30")) {
            coin = 21500;
        } else if (sku.equals("coin_0")) {
            // coin = 500;
        }

        //editor.putInt("COIN", G.preferences.getInt("COIN", G.COIN_DEFULT) + coin);
        //editor.commit();
        PrefSecure.put(editor, "COIN", PrefSecure.getInt("COIN", G.COIN_DEFULT) + coin);
        //txtMenuMony.setText("" + G.preferences.getInt("COIN", G.COIN_DEFULT));
        txtMenuMony.setText("" + PrefSecure.getInt("COIN", G.COIN_DEFULT));
        soundMony.play();
    }


    public boolean isPackageInstalled(String PackageName) {
        //com.farsitel.bazaar
        PackageManager manager = getPackageManager();
        boolean isAppInstalled = false;
        try {
            manager.getPackageInfo(PackageName, PackageManager.GET_ACTIVITIES);
            isAppInstalled = true;
        }
        catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return isAppInstalled;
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

        BuildableBitmapTextureAtlas menuMapAtlas = new BuildableBitmapTextureAtlas(getTextureManager(), 1024, 1024);
        rMenuMap = BitmapTextureAtlasTextureRegionFactory.createFromAsset(menuMapAtlas, this, "menu/menumap.png");
        rbirdFlay = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(menuMapAtlas, this, "menu/bird.png", 3, 2);
        rStars = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(menuMapAtlas, this, "menu/starts.png", 3, 3);
        rAttention = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(menuMapAtlas, this, "menu/attention.png", 3, 3);
        rCoin = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(menuMapAtlas, this, "setting/coin.png", 3, 2);
        rFlag = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(menuMapAtlas, this, "menu/flag.png", 3, 2);
        rFlagPlace = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(menuMapAtlas, this, "menu/flagplace.png", 2, 1);
        rStar = BitmapTextureAtlasTextureRegionFactory.createTiledFromAsset(menuMapAtlas, this, "menu/star.png", 2, 1);

        try {
            menuMapAtlas.build(new BlackPawnTextureAtlasBuilder<IBitmapTextureAtlasSource, BitmapTextureAtlas>(0, 1, 1));
        }
        catch (TextureAtlasBuilderException e) {
            e.printStackTrace();
        }

        final ITexture strokeFontTexture = new BitmapTextureAtlas(this.getTextureManager(), 128, 62, TextureOptions.BILINEAR);

        fontMenuMony = new StrokeFont(this.getFontManager(), strokeFontTexture, Typeface.create(Typeface.DEFAULT, Typeface.BOLD), 24, true, Color.WHITE, 2, Color.BLACK);
        fontMenuMony.load();

        menuMapAtlas.load();

        MusicFactory.setAssetBasePath("sfx/");
        SoundFactory.setAssetBasePath("sfx/");
        try {
            musicMenu = MusicFactory.createMusicFromAsset(getMusicManager(), this, "game/menu.mp3");
            musicMenu.setLooping(true);
            musicMenu.setVolume(0.5f);
        }
        catch (Exception e) {}

        // Load Sound
        try {
            soundFlag = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/flag.mp3");
            soundCant = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/cant.mp3");
            soundOpenLevel = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/openlevel.mp3");
            soundOpenSetting = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/opensetting.mp3");
            soundOpenlist = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/openlist.mp3");
            soundMony = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/money.mp3");
            soundStar = SoundFactory.createSoundFromAsset(getSoundManager(), this, "game/star.mp3");
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        pOnCreateResourcesCallback.onCreateResourcesFinished();
    }


    @Override
    public synchronized void onPauseGame() {
        if (musicMenu != null && musicMenu.isPlaying()) {
            musicMenu.pause();
        }
        super.onPauseGame();
    }


    @Override
    public synchronized void onResumeGame() {
        if (musicMenu != null && !musicMenu.isPlaying()) {
            musicMenu.play();
        }
        super.onResumeGame();
    }


    @Override
    protected void onCreate(Bundle pSavedInstanceState) {
        super.onCreate(pSavedInstanceState);
        editor = G.preferences.edit();

        if (G.iabPermissionId > 0) {
            processIAB();
        }
    }


    @Override
    public void onCreateScene(OnCreateSceneCallback pOnCreateSceneCallback) throws Exception {
        scene = new Scene();

        //editor.putInt("COIN", G.preferences.getInt("COIN", G.COIN_DEFULT));
        //editor.commit();
        Log.i("COIN", "" + PrefSecure.getInt("COIN", G.COIN_DEFULT));
        PrefSecure.put(editor, "COIN", PrefSecure.getInt("COIN", G.COIN_DEFULT));
        //levelLoad = G.preferences.getInt("FLAG", 1);
        levelLoad = PrefSecure.getInt("FLAG", 1);

        //createMenuMap(G.preferences.getInt("COIN", G.COIN_DEFULT));
        createMenuMap(PrefSecure.getInt("COIN", G.COIN_DEFULT));
        stars();
        starsManager();
        upgrateNote();
        pOnCreateSceneCallback.onCreateSceneFinished(scene);
    }


    @Override
    public void onPopulateScene(Scene pScene, OnPopulateSceneCallback pOnPopulateSceneCallback) throws Exception {
        pOnPopulateSceneCallback.onPopulateSceneFinished();
    }


    private void upgrateNote() {
        note = new AnimatedSprite(420, 430, rAttention, getVertexBufferObjectManager());
        note.animate(new long[]{ 1500, 85, 75, 75, 75, 75, 75, 75 }, 0, 7, true);
        //if (G.preferences.getFloat("G_SPELLS", G.DEFULT_SPELLS) == 0 || (int) (G.preferences.getInt("G_LEVEL", G.DEFULT_LEVEL) / 7.1f) < 10) {
        if (PrefSecure.getFloat("G_SPELLS", G.DEFULT_SPELLS) == 0 || (int) (PrefSecure.getInt("G_LEVEL", G.DEFULT_LEVEL) / 7.1f) < 10) {
            note.setVisible(true);
        } else {
            note.setVisible(false);
        }
        scene.attachChild(note);
    }


    private void setUpUserLimitTimeElaps(final String key) {
        final CurrentTimeMillis.DataRecived listener = new DataRecived() {

            @Override
            public void onDataRecive(long data) {
                final long time = myTimeMillisClass.getElapsed(key, data);
                if (time == 0) {
                    Log.i("TIME", "NO LIMIT");
                    myTimeMillisClass.setLimited("STAR", 5 * 60 * 1000);
                    processStarElapsed(5 * 60 * 1000);
                    showTimeElapsDialog(5 * 60 * 1000);
                } else {
                    Log.e("TIME", "" + time);
                    showTimeElapsDialog(time);
                    processStarElapsed(time);
                }
            }
        };

        myTimeMillisClass.runTimeElapsLimit(listener);
    }


    private void stars() {
        //int stars = G.preferences.getInt("STARS", 0);
        int stars = PrefSecure.getInt("STARS", 0);

        arrayStars.clear();
        arrayStars.add(new AnimatedSprite(554, 8, 34, 32, rStars, getVertexBufferObjectManager()));
        arrayStars.add(new AnimatedSprite(arrayStars.get(0).getX() + 34 + 14, 8, 34, 32, rStars, getVertexBufferObjectManager()));
        arrayStars.add(new AnimatedSprite(arrayStars.get(1).getX() + 34 + 14, 8, 34, 32, rStars, getVertexBufferObjectManager()));
        arrayStars.add(new AnimatedSprite(arrayStars.get(2).getX() + 34 + 14, 8, 34, 32, rStars, getVertexBufferObjectManager()));
        arrayStars.add(new AnimatedSprite(arrayStars.get(3).getX() + 34 + 14, 8, 34, 32, rStars, getVertexBufferObjectManager()));
        arrayStars.add(new AnimatedSprite(arrayStars.get(4).getX() + 34 + 14, 8, 34, 32, rStars, getVertexBufferObjectManager()));

        for (int i = stars; i < arrayStars.size() - 1; i++) {
            scene.attachChild(arrayStars.get(i));
        }

        for (int i = stars - 1; i >= 0; i--) {
            arrayStars.get(i).stopAnimation(8);
            arrayStars.get(i).setAlpha(95);
            scene.attachChild(arrayStars.get(i));
        }

        arrayStars.get(stars).animate(new long[]{ 1750, 85, 75, 75, 75, 75, 75, 75 }, 0, 7, true);
        attention = new AnimatedSprite(arrayStars.get(stars).getX(), 8 + arrayStars.get(stars).getHeight() - 15, 22, 22, rAttention, getVertexBufferObjectManager());
        attention.animate(new long[]{ 2250, 85, 75, 75, 75, 75, 75, 75 }, 0, 7, true);
        attention.setVisible(false);

        scene.attachChild(attention);
    }


    private void starsManager() {
        //int stars = G.preferences.getInt("STARS", 0);
        int stars = PrefSecure.getInt("STARS", 0);

        for (int i = 0; i < arrayStars.size() - 1; i++) {
            arrayStars.get(i).stopAnimation(0);
            arrayStars.get(i).setAlpha(1);
        }

        for (int i = stars - 1; i >= 0; i--) {
            arrayStars.get(i).stopAnimation(8);
            arrayStars.get(i).setAlpha(95);
        }

        Log.i("START??", "" + stars);
        arrayStars.get(stars).animate(new long[]{ 1750, 85, 75, 75, 75, 75, 75, 75 }, 0, 7, true);
        if (stars > 0) {
            attention.setVisible(true);
            attention.setPosition(arrayStars.get(stars - 1).getX(), arrayStars.get(stars).getY() + arrayStars.get(stars).getHeight() - 15);
        } else {
            attention.setVisible(false);
        }
    }


    private void createMenuMap(int coin) {
        Sprite sMenuMap = new Sprite(0, 0, rMenuMap, getVertexBufferObjectManager());
        AnimatedSprite sCoin = new AnimatedSprite(20, 11, rCoin, getVertexBufferObjectManager());
        scene.attachChild(sMenuMap);
        scene.attachChild(sCoin);
        sCoin.animate(125);

        scene.setOnSceneTouchListener(new IOnSceneTouchListener() {

            @Override
            public boolean onSceneTouchEvent(Scene pScene, TouchEvent pSceneTouchEvent) {
                if (pSceneTouchEvent.isActionUp()) {
                    canResumeTapsell = true;
                    if (pSceneTouchEvent.getY() >= 400) {
                        manageMenuBottomClick(pSceneTouchEvent.getX());
                    } else if (pSceneTouchEvent.getY() <= 48) {
                        manageMenuStarsClick(pSceneTouchEvent.getX());
                    }
                    return true;
                }
                return false;
            }
        });

        txtMenuMony = new Text(54, 11, fontMenuMony, "9876543210", getVertexBufferObjectManager());
        //String strMony = new DecimalFormat("00,000").format(coin);
        //txtMenuMony.setText(strMony);
        txtMenuMony.setText("" + coin);
        scene.attachChild(txtMenuMony);

        createBirdsOnMenu();
        new FlagManager().crateFlagOnMenu(BaseActivityMenu.this);
    }


    private void createBirdsOnMenu() {
        int x = 322, y = 80;

        AnimatedSprite bird_1 = new AnimatedSprite(x, y, rbirdFlay, getVertexBufferObjectManager());
        AnimatedSprite bird_2 = new AnimatedSprite(x + 206, y - 16, rbirdFlay, getVertexBufferObjectManager());
        AnimatedSprite bird_3 = new AnimatedSprite(x + 378, y + 11, rbirdFlay, getVertexBufferObjectManager());

        bird_2.setFlippedHorizontal(true);

        bird_1.animate(new long[]{ 100, 100, 100, 100, 100 }, 0, 4, true);
        bird_2.animate(new long[]{ 100, 110, 110, 110, 110 }, 0, 4, true);
        bird_3.animate(new long[]{ 120, 120, 120, 120, 120 }, 0, 4, true);

        Path path_1 = new Path(3).to(32, y).to(32 + 600, y).to(32, y);
        Path path_2 = new Path(3).to(528, y - 16).to(128, y - 16).to(528, y - 16);
        Path path_3 = new Path(3).to(700, y + 11).to(80, y + 11).to(700, y + 11);

        bird_1.registerEntityModifier(new LoopEntityModifier(new PathModifier(15, path_1, EaseSineInOut.getInstance())));
        bird_2.registerEntityModifier(new LoopEntityModifier(new PathModifier(15, path_2, EaseSineInOut.getInstance())));
        bird_3.registerEntityModifier(new LoopEntityModifier(new PathModifier(20, path_3, EaseSineInOut.getInstance())));

        scene.attachChild(bird_1);
        scene.attachChild(bird_2);
        scene.attachChild(bird_3);
    }


    private void manageMenuBottomClick(float X) {
        if (X >= 35 && X <= 125) { //1
            G.sendGoogleEvent("Menu", "MenuClick", "Map");

            G.toast("حمله به سایرین در نسخه ی بعدی فعال خواهد شد", true);
            intentToClass(ActivityWorld.class);
            /*
            int star = G.preferences.getInt("STARS", 0);
            if (star < 5) {
                editor.putInt("STARS", G.preferences.getInt("STARS", 0) + 1);
                editor.commit();
            }
            starsManager();
            */
        } else if (X >= 195 && X <= 285) { //2
            G.sendGoogleEvent("Menu", "MenuClick", "levelClick");

            levelClick();
            dataToserver(false);
        } else if (X >= 355 && X <= 445) { //3
            G.sendGoogleEvent("Menu", "MenuClick", "ActivitySettings");

            /*
            editor.putInt("STARS", 0);
            editor.commit();
            starsManager();
            */
            soundOpenSetting.play();
            intentToClass(BaseActivitySettings.class);
        } else if (X >= 515 && X <= 605) { //4
            G.sendGoogleEvent("Menu", "MenuClick", "TopList");

            dataToserver(true);
            /*
            //if (G.preferences.getString("NAME", "").equals("")) {
            if (PrefSecure.getString("NAME", "").equals("")) {
                getNameDialog();
            } else {
                dataToserver();
            }
            */
        } else if (X >= 675 && X <= 765) { //5
            G.sendGoogleEvent("Menu", "MenuClick", "COIN");

            soundMony.play();
            isAvaliabeTapsellADS(true, false);
        }
    }


    private void getNameDialog() {
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                final Dialog dialog = new Dialog(BaseActivityMenu.this);

                LinearLayout layout = new LinearLayout(BaseActivityMenu.this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(8, 8, 8, 8);
                G.setBackgroundDrawable(layout, G.getGradientDrawable("#FFFFFF", 12));

                TextView txtName = new TextView(BaseActivityMenu.this);
                txtName.setText("       " + "نام خود را وارد کنید" + "       ");
                txtName.setGravity(Gravity.CENTER);
                txtName.setTextColor(android.graphics.Color.parseColor("#CF000F"));
                txtName.setTypeface(Typeface.DEFAULT_BOLD);
                txtName.setTextSize(17);
                layout.addView(txtName);

                final EditText edtName = new EditText(BaseActivityMenu.this);
                edtName.setGravity(Gravity.CENTER);
                edtName.setHint("نام شما");
                // edtName.setFilters(new InputFilter[]{ new InputFilter.LengthFilter(12) });
                edtName.setHintTextColor(android.graphics.Color.parseColor("#0FCF00"));
                edtName.setTextColor(android.graphics.Color.parseColor("#0FCF00"));
                edtName.setTypeface(Typeface.DEFAULT_BOLD);
                edtName.setTextSize(17);
                layout.addView(edtName);

                edtName.setFilters(new InputFilter[]{ new InputFilter() {

                            @Override
                            public CharSequence filter(CharSequence src, int start,
                                                       int end, Spanned dst, int dstart, int dend) {
                                if (src.equals("")) { // for backspace
                                    return src;
                                }
                                if ( !src.toString().matches(" ") && edtName.getText().length() <= 12) {
                                    return src;
                                }
                                return "";
                            }
                        }
                });

                Button btnSetName = new Button(BaseActivityMenu.this);
                G.setBackgroundDrawable(btnSetName, G.getGradientDrawable("#4183D7", 17));
                btnSetName.setText(" ثبت ");
                btnSetName.setTypeface(Typeface.DEFAULT_BOLD);
                //btnSetName.setLayoutParams((new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)));
                btnSetName.setTextColor(android.graphics.Color.parseColor("#FFFFFF"));
                layout.addView(btnSetName);

                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialog.setContentView(layout);
                dialog.setCancelable(true);

                try {
                    dialog.show();
                }
                catch (BadTokenException e) {
                    e.printStackTrace();
                }

                btnSetName.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        if (edtName.getText().length() > 2) {
                            chekName(edtName.getText().toString(), dialog);
                        } else {
                            G.toast("اسم شما باید حروف بیشتری داشته باشد", true);
                        }
                    }
                });

                dialog.setOnDismissListener(new OnDismissListener() {

                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        hideNavigation();
                    }
                });

            }

        });
    }


    private void chekName(final String name, final Dialog dialog) {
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
                        dataToserver(true);
                        intentToClass(ActivityTopList.class);
                        G.toast("ثبت شد", true);
                    } else if (doc.body().text().equals("0")) {
                        G.toast("ثبت این نام ممکن نیست", true);
                    }
                }
                catch (IOException e) {
                    G.toast("ارتباط برقرار نشد", false);
                }
            }
        }).start();
    }


    private void dataToserver(final boolean toast) {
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
                                             .data("action", "data")
                                             .data("uuid", G.getUUID())
                                             //.data("kill", "" + G.preferences.getInt("KILL", 0))
                                             .data("kill", "" + PrefSecure.getInt("KILL", 0))
                                             //.data("hurt", "" + G.preferences.getInt("HURT", 0))
                                             .data("hurt", "" + PrefSecure.getInt("HURT", 0))
                                             //.data("mony", "" + G.preferences.getInt("MONY", 0))
                                             .data("mony", "" + PrefSecure.getInt("MONY", 0))
                                             //.data("play", "" + G.preferences.getInt("PLAY", 0))
                                             .data("play", "" + PrefSecure.getInt("PLAY", 0))
                                             //.data("win", "" + G.preferences.getInt("WIN", 0))
                                             .data("win", "" + PrefSecure.getInt("WIN", 0))
                                             //.data("lose", "" + G.preferences.getInt("LOSE", 0))
                                             .data("lose", "" + PrefSecure.getInt("LOSE", 0))
                                             .execute();

                    Document doc = response.parse();
                    Log.i("REG", "" + doc.body().text());
                    // G.toast(doc.body().text(), false);

                    if (toast) {
                        intentToClass(ActivityTopList.class);
                        soundOpenlist.play();
                    }
                }
                catch (IOException e) {
                    if (toast) {
                        G.toast("ارتباط برقرار نشد", false);
                    }
                }
            }
        }).start();
    }


    private void manageMenuStarsClick(float X) {
        G.sendGoogleEvent("Menu", "MenuClick", "StarsClick");

        // if (G.preferences.getInt("STARS", 0) > 0) {
        if (PrefSecure.getInt("STARS", 0) > 0) {
            if (X >= arrayStars.get(0).getX() && X <= arrayStars.get(1).getX()) { //1
                setUpUserLimitTimeElaps("STAR");
            } else if (X >= arrayStars.get(1).getX() && X <= arrayStars.get(2).getX()) { //2
                setUpUserLimitTimeElaps("STAR");
            } else if (X >= arrayStars.get(2).getX() && X <= arrayStars.get(3).getX()) { //3
                setUpUserLimitTimeElaps("STAR");
            } else if (X >= arrayStars.get(3).getX() && X <= arrayStars.get(4).getX()) { //4
                setUpUserLimitTimeElaps("STAR");
            } else if (X >= arrayStars.get(4).getX() && X <= 800) { //5
                setUpUserLimitTimeElaps("STAR");
            }
        }
    }


    private void dialogLevelClick(final boolean status) {
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {

                final Dialog dialog = new Dialog(BaseActivityMenu.this);

                LinearLayout layout = new LinearLayout(BaseActivityMenu.this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(8, 8, 8, 8);
                G.setBackgroundDrawable(layout, G.getGradientDrawable(MyColor.WHITE, 12));

                TextView txtName = new TextView(BaseActivityMenu.this);
                txtName.setText("میزان سختی مرحله را انتخاب کنید");
                txtName.setGravity(Gravity.CENTER);
                txtName.setTextColor(android.graphics.Color.parseColor(MyColor.RED));
                txtName.setTypeface(Typeface.DEFAULT_BOLD);
                txtName.setTextSize(17);
                layout.addView(txtName);

                TextView btnEasy = new TextView(BaseActivityMenu.this);
                M.DialogSettings(btnEasy);
                G.setBackgroundDrawable(btnEasy, G.getGradientDrawable(MyColor.GREEN, 12));
                btnEasy.setText(" آسان ");
                btnEasy.setTextColor(android.graphics.Color.parseColor(MyColor.WHITE));
                layout.addView(btnEasy);

                TextView btnHard = new TextView(BaseActivityMenu.this);
                M.DialogSettings(btnHard);
                G.setBackgroundDrawable(btnHard, G.getGradientDrawable(MyColor.RED, 12));
                btnHard.setText(" سخت ");
                layout.addView(btnHard);

                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialog.setContentView(layout);
                dialog.setCancelable(status);

                btnEasy.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        G.sendGoogleEvent("Menu", "GAME_HARD", "Easy");

                        mode = 1;
                        dialog.dismiss();

                        //if (G.preferences.getInt("STARS", 0) < 5) {
                        if (PrefSecure.getInt("STARS", 0) < 5) {
                            //editor.putInt("STARS", G.preferences.getInt("STARS", 0) + 1);
                            //editor.commit();
                            PrefSecure.put(editor, "STARS", PrefSecure.getInt("STARS", 0) + 1);
                        }

                        //if (G.preferences.getInt("LVL_" + levelLoad, 0) < 3) {
                        if (PrefSecure.getInt("LVL_" + levelLoad, 0) < 3) {
                            //editor.putInt("LVL_" + levelLoad, G.preferences.getInt("LVL_" + levelLoad, 0) + 1);
                            //editor.putInt("LVL_LOCK", G.preferences.getInt("LVL_LOCK", 0) + 1);
                            //editor.commit();

                            PrefSecure.put(editor, "LVL_" + levelLoad, PrefSecure.getInt("LVL_" + levelLoad, 0) + 1);
                            PrefSecure.put(editor, "LVL_LOCK", PrefSecure.getInt("LVL_LOCK", 0) + 1);
                        }

                        intentToClass(BaseActivityGame.class);
                    }
                });

                btnHard.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        G.sendGoogleEvent("Menu", "GAME_HARD", "Hard");

                        mode = 3;
                        dialog.dismiss();

                        //if (G.preferences.getInt("STARS", 0) < 5) {
                        if (PrefSecure.getInt("STARS", 0) < 5) {
                            //editor.putInt("STARS", G.preferences.getInt("STARS", 0) + 1);
                            //editor.commit();
                            PrefSecure.put(editor, "STARS", PrefSecure.getInt("STARS", 0) + 1);
                        }

                        //if (G.preferences.getInt("LVL_" + levelLoad, 0) < 3) {
                        if (PrefSecure.getInt("LVL_" + levelLoad, 0) < 3) {
                            //editor.putInt("LVL_" + levelLoad, G.preferences.getInt("LVL_" + levelLoad, 0) + 1);
                            //editor.putInt("LVL_LOCK", G.preferences.getInt("LVL_LOCK", 0) + 1);
                            //editor.commit();

                            PrefSecure.put(editor, "LVL_" + levelLoad, PrefSecure.getInt("LVL_" + levelLoad, 0) + 1);
                            PrefSecure.put(editor, "LVL_LOCK", PrefSecure.getInt("LVL_LOCK", 0) + 1);
                        }

                        intentToClass(BaseActivityGame.class);
                    }
                });

                try {
                    dialog.show();
                }
                catch (BadTokenException e) {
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


    private void levelClick() {
        //if (G.preferences.getInt("KILL", 0) >= (G.preferences.getInt("ALL_LVL_KILL", 0) + ((levelLoad - 1) * 185))) {
        //if (G.preferences.getInt("LVL_" + levelLoad, 0) < 3) {
        if (PrefSecure.getInt("KILL", 0) >= (PrefSecure.getInt("ALL_LVL_KILL", 0) + ((levelLoad - 1) * 185))) {
            if (PrefSecure.getInt("LVL_" + levelLoad, 0) < 3) {
                //editor.putInt("FLAG", levelLoad);
                //editor.commit();
                PrefSecure.put(editor, "FLAG", levelLoad);
                // if (G.preferences.getInt("STARS", 0) < 5) {
                if (PrefSecure.getInt("STARS", 0) < 5) {
                    dialogLevelClick(true);
                } else {
                    soundCant.play();
                    G.toast("هیچ ستاره ایی ندارید", false);
                    isAvaliabeTapsellADS(false, true);
                }
            } else {
                soundCant.play();
                G.toast("این مرحله قفل شده", false);
                FlagManager flagmanage = FlagManager.flagmanager;
                flagmanage.flagAnimate(flagmanage.arrayFlag.get(levelLoad - 1));
                isAvaliabeTapsellADS(false, false);
            }
        } else {
            soundCant.play();
            //G.toast("حداقل کشتن " + (G.preferences.getInt("ALL_LVL_KILL", 0) + ((levelLoad - 1) * 185)) + " دشمن لازم است", true);
            G.toast("حداقل کشتن " + (PrefSecure.getInt("ALL_LVL_KILL", 0) + ((levelLoad - 1) * 185)) + " دشمن لازم است", true);
        }
    }


    private void showDialogADS(final String text, final int code) {
        G.sendGoogleEvent("Menu", "showDialogADS", "text : " + text + " code : " + code);

        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {

                final Dialog dialog = new Dialog(BaseActivityMenu.this);

                LinearLayout layout = new LinearLayout(BaseActivityMenu.this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(8, 8, 8, 8);
                G.setBackgroundDrawable(layout, G.getGradientDrawable("#FFFFFF", 12));

                TextView txtName = new TextView(BaseActivityMenu.this);
                txtName.setText("       " + text + "       ");
                txtName.setGravity(Gravity.CENTER);
                txtName.setTextColor(android.graphics.Color.parseColor("#CF000F"));
                txtName.setTypeface(Typeface.DEFAULT_BOLD);
                txtName.setTextSize(17);
                layout.addView(txtName);

                TextView btnShow = new TextView(BaseActivityMenu.this);
                M.DialogSettings(btnShow);
                G.setBackgroundDrawable(btnShow, G.getGradientDrawable("#4183D7", 12));
                btnShow.setText(" ویدئو ببینید ");
                btnShow.setTextColor(android.graphics.Color.parseColor("#FFFFFF"));
                layout.addView(btnShow);

                TextView btnCost = new TextView(BaseActivityMenu.this);
                M.DialogSettings(btnCost);
                G.setBackgroundDrawable(btnCost, G.getGradientDrawable("#1E824C", 12));
                btnCost.setText(" پرداخت 60 سکه ");
                layout.addView(btnCost);

                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialog.setContentView(layout);
                dialog.setCancelable(true);

                btnShow.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                        showVideo(code);
                    }
                });

                btnCost.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        //if (G.preferences.getInt("COIN", 0) >= 60) {
                        if (PrefSecure.getInt("COIN", 0) >= 60) {
                            dialog.dismiss();
                            //editor.putInt("COIN", G.preferences.getInt("COIN", G.COIN_DEFULT) - 60);
                            //editor.commit();
                            PrefSecure.put(editor, "COIN", PrefSecure.getInt("COIN", G.COIN_DEFULT) - 60);
                            if (code == 3322) {
                                for (int i = 1; i <= 12; i++) {
                                    //editor.putInt("LVL_" + i, 0);
                                    //editor.putInt("LVL_LOCK", 0);
                                    // editor.putInt("ALL_LVL_KILL", G.preferences.getInt("KILL", 0));
                                    //editor.commit();

                                    PrefSecure.put(editor, "LVL_" + i, 0);
                                    PrefSecure.put(editor, "LVL_LOCK", 0);
                                    PrefSecure.put(editor, "ALL_LVL_KILL", PrefSecure.getInt("KILL", 0));
                                }
                                FlagManager.flagmanager.flagAnimate(FlagManager.flagmanager.arrayFlag.get(0));
                            } else {
                                //if (G.preferences.getInt("LVL_" + levelLoad, 0) < 3) {
                                if (PrefSecure.getInt("LVL_" + levelLoad, 0) < 3) {
                                    //editor.putInt("LVL_" + levelLoad, G.preferences.getInt("LVL_" + levelLoad, 0) + 1);
                                    //editor.putInt("LVL_LOCK", G.preferences.getInt("LVL_LOCK", 0) + 1);
                                    //editor.commit();

                                    PrefSecure.put(editor, "LVL_" + levelLoad, PrefSecure.getInt("LVL_" + levelLoad, 0) + 1);
                                    PrefSecure.put(editor, "LVL_LOCK", PrefSecure.getInt("LVL_LOCK", 0) + 1);
                                }
                                dialogLevelClick(false);
                            }
                        } else {
                            G.toast("سکه کافی نیست !", false);
                        }
                    }
                });

                try {
                    dialog.show();
                }
                catch (BadTokenException e) {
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


    private void isAvaliabeTapsellADS(final boolean play, final boolean status) {
        DeveloperInterface.getInstance(getApplicationContext()).checkCtaAvailability(
                getApplicationContext(), DeveloperInterface.DEFAULT_MIN_AWARD,
                DeveloperInterface.VideoPlay_TYPE, new CheckCtaAvailabilityResponseHandler() {

                    @Override
                    public void onResponse(Boolean isConnected, Boolean isAvailable) {
                        Log.e("tpsl", isConnected + " " + isAvailable);
                        if (isConnected) {
                            if (isAvailable) {
                                if (play) {
                                    showVideo(DeveloperInterface.TAPSELL_DIRECT_ADD_REQUEST_CODE);
                                } else {
                                    showDialogADS((status ? "برای وارد شدن بدون ستاره" : "برای ورود به مرحله قفل شده"), 3321);
                                }
                            } else {
                                G.sendGoogleEvent("Menu", "isAvailableADS", "NO");

                                G.toast("ویدئو در دسترس نیست", true);
                                if (play) {
                                    dialogFreeCoin();
                                } else {
                                    showDialogADS((status ? "برای وارد شدن بدون ستاره" : "برای ورود به مرحله قفل شده"), 3321);
                                }
                            }
                        } else {
                            G.sendGoogleEvent("Menu", "ConnectADS", "Error");

                            G.toast("ارتباط برقرار نشد", true);
                            if (play) {
                                dialogFreeCoin();
                            } else {
                                showDialogADS((status ? "برای وارد شدن بدون ستاره" : "برای ورود به مرحله قفل شده"), 3321);
                            }
                        }
                    }
                });
    }


    private void showVideo(int requestCode) {
        G.sendGoogleEvent("Menu", "showVideo", "showVideo()");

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
        Log.d(IABHelper.TAG, "onActivityResult(" + requestCode + "," + resultCode + "," + data);

        try {
            // Pass on the activity result to the helper for handling
            if (G.iabPermissionId > 0) {
                if ( !IABHelper.helper.handleActivityResult(requestCode, resultCode, data)) {
                    super.onActivityResult(requestCode, resultCode, data);
                } else {
                    Log.d(IABHelper.TAG, "onActivityResult handled by IABUtil.");
                }
            }

            Log.i("tpsl", "requestCode : " + requestCode);
            Log.i("tpsl", "CONNECTED_RESPONSE : " + data.hasExtra(DeveloperInterface.TAPSELL_DIRECT_CONNECTED_RESPONSE));
            Log.i("tpsl", "AVAILABLE_RESPONSE : " + data.hasExtra(DeveloperInterface.TAPSELL_DIRECT_AVAILABLE_RESPONSE));
            Log.i("tpsl", "AWARD_RESPONSE : " + data.hasExtra(DeveloperInterface.TAPSELL_DIRECT_AWARD_RESPONSE));
            Log.i("tpsl", "CONNECTED_RESPONSE : " + data.getBooleanExtra(DeveloperInterface.TAPSELL_DIRECT_CONNECTED_RESPONSE, false));
            Log.i("tpsl", "AVAILABLE_RESPONSE : " + data.getBooleanExtra(DeveloperInterface.TAPSELL_DIRECT_AVAILABLE_RESPONSE, false));
            Log.i("tpsl", "AWARD_RESPONSE : " + data.getIntExtra(DeveloperInterface.TAPSELL_DIRECT_AWARD_RESPONSE, -1));

            if (requestCode == DeveloperInterface.TAPSELL_DIRECT_ADD_REQUEST_CODE) {

                int price = data.getIntExtra(DeveloperInterface.TAPSELL_DIRECT_AWARD_RESPONSE, -1);

                if (price > 0) {
                    //price = 8 * (1 + (int) (G.preferences.getFloat("G_CINEMA", G.DEFULT_CINEMA)));
                    price = 8 * (1 + (int) (PrefSecure.getFloat("G_CINEMA", G.DEFULT_CINEMA)));

                    //txtMenuMony.setText("" + G.preferences.getInt("COIN", G.COIN_DEFULT) + price);
                    txtMenuMony.setText("" + (PrefSecure.getInt("COIN", G.COIN_DEFULT) + price));

                    //editor.putInt("COIN", G.preferences.getInt("COIN", G.COIN_DEFULT) + price);
                    //editor.putInt("MONY", G.preferences.getInt("MONY", 0) + price);
                    //editor.commit();
                    PrefSecure.put(editor, "COIN", PrefSecure.getInt("COIN", G.COIN_DEFULT) + price);
                    PrefSecure.put(editor, "MONY", PrefSecure.getInt("MONY", 0) + price);
                    G.toast(price + " سکه اضافه شد ", true);
                } else {
                    G.toast("سکه ایی نگرفتی !", true);
                    dialogFreeCoin();
                }
            } else if (requestCode == 3321) {
                int price = data.getIntExtra(DeveloperInterface.TAPSELL_DIRECT_AWARD_RESPONSE, -1);
                if (price > 0) {
                    //if (G.preferences.getInt("LVL_" + levelLoad, 0) < 3) {
                    if (PrefSecure.getInt("LVL_" + levelLoad, 0) < 3) {
                        //editor.putInt("LVL_" + levelLoad, G.preferences.getInt("LVL_" + levelLoad, 0) + 1);
                        //editor.putInt("LVL_LOCK", G.preferences.getInt("LVL_LOCK", 0) + 1);
                        //editor.commit();

                        PrefSecure.put(editor, "LVL_" + levelLoad, PrefSecure.getInt("LVL_" + levelLoad, 0) + 1);
                        PrefSecure.put(editor, "LVL_LOCK", PrefSecure.getInt("LVL_LOCK", 0) + 1);
                    }
                    dialogLevelClick(false);
                } else {
                    G.toast("ویدئو رو باید کامل ببینید", true);
                }
            } else if (requestCode == 3322) {
                int price = data.getIntExtra(DeveloperInterface.TAPSELL_DIRECT_AWARD_RESPONSE, -1);
                if (price > 0) {
                    for (int i = 1; i <= 12; i++) {
                        //editor.putInt("LVL_" + i, 0);
                        //editor.putInt("LVL_LOCK", 0);
                        // editor.putInt("ALL_LVL_KILL", G.preferences.getInt("KILL", 0));
                        //editor.commit();

                        PrefSecure.put(editor, "LVL_" + i, 0);
                        PrefSecure.put(editor, "LVL_LOCK", 0);
                        PrefSecure.put(editor, "ALL_LVL_KILL", PrefSecure.getInt("KILL", 0));
                    }
                    FlagManager.flagmanager.flagAnimate(FlagManager.flagmanager.arrayFlag.get(0));
                } else {
                    G.toast("ویدئو رو باید کامل ببینید", true);
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void dialogFreeCoin() {
        if (G.iabPermissionId > 0) {
            G.HANDLER.post(new Runnable() {

                @Override
                public void run() {

                    final Dialog dialog = new Dialog(BaseActivityMenu.this);

                    LinearLayout layout = new LinearLayout(BaseActivityMenu.this);
                    layout.setOrientation(LinearLayout.VERTICAL);
                    layout.setPadding(8, 8, 8, 8);
                    G.setBackgroundDrawable(layout, G.getGradientDrawable("#FFFFFF", 12));

                    TextView txtName = new TextView(BaseActivityMenu.this);
                    M.DialogSettings(txtName);
                    txtName.setText("برای دریافت سکه ، از موارد زیر انتخاب کنید");
                    txtName.setTextColor(android.graphics.Color.parseColor("#1F3A93"));
                    txtName.setTextSize(17);
                    layout.addView(txtName);

                    TextView txtIAB = new TextView(BaseActivityMenu.this);
                    M.DialogSettings(txtIAB);
                    txtIAB.setTextSize(16);
                    G.setBackgroundDrawable(txtIAB, G.getGradientDrawable("#F7CA18", 12));
                    txtIAB.setText(" خرید بسته های مختلف سکه ");
                    if (G.iabPermissionId > 0) {
                        layout.addView(txtIAB);
                    }

                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                    dialog.setContentView(layout);
                    dialog.setCancelable(true);

                    txtIAB.setOnClickListener(new OnClickListener() {

                        @Override
                        public void onClick(View v) {
                            dialog.dismiss();
                            dialogIAB();
                        }
                    });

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
    }


    private void dialogIAB() {
        G.sendGoogleEvent("Menu", "dialogIAB", "dialogIAB()");

        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                final Dialog dialog = new Dialog(BaseActivityMenu.this);

                HorizontalScrollView scroll = new HorizontalScrollView(BaseActivityMenu.this);

                LinearLayout layoutMain = new LinearLayout(BaseActivityMenu.this);
                layoutMain.setOrientation(LinearLayout.HORIZONTAL);
                layoutMain.setPadding(8, 8, 8, 8);
                G.setBackgroundDrawable(layoutMain, G.getGradientDrawable("#FFFFFF", 12));

                TextView txt_1 = new TextView(BaseActivityMenu.this);
                M.DialogSettings(txt_1);
                G.setBackgroundDrawable(txt_1, G.getGradientDrawable("#6C7A89", 12));
                txt_1.setText(" ۴۵۰ سکه \n "
                        + "۱۰۰۰ تومان ");
                layoutMain.addView(txt_1);

                TextView txt_2 = new TextView(BaseActivityMenu.this);
                M.DialogSettings(txt_2);
                G.setBackgroundDrawable(txt_2, G.getGradientDrawable("#22313F", 12));
                txt_2.setText(" ۱۰۰۰ سکه \n "
                        + " ۲۰۰۰ تومان ");
                layoutMain.addView(txt_2);

                TextView txt_5 = new TextView(BaseActivityMenu.this);
                M.DialogSettings(txt_5);
                G.setBackgroundDrawable(txt_5, G.getGradientDrawable("#674172", 12));
                txt_5.setText(" ۳۰۰۰ سکه \n "
                        + " ۵۰۰۰ تومان ");
                layoutMain.addView(txt_5);

                TextView txt_7 = new TextView(BaseActivityMenu.this);
                M.DialogSettings(txt_7);
                G.setBackgroundDrawable(txt_7, G.getGradientDrawable("#1E8BC3", 12));
                txt_7.setText(" ۴۵۰۰ سکه \n "
                        + " ۷۰۰۰ تومان ");
                layoutMain.addView(txt_7);

                TextView txt_10 = new TextView(BaseActivityMenu.this);
                M.DialogSettings(txt_10);
                G.setBackgroundDrawable(txt_10, G.getGradientDrawable("#1E824C", 12));
                txt_10.setText(" ۶۵۰۰ سکه \n "
                        + " ۱۰۰۰۰ تومان ");
                layoutMain.addView(txt_10);

                TextView txt_15 = new TextView(BaseActivityMenu.this);
                M.DialogSettings(txt_15);
                G.setBackgroundDrawable(txt_15, G.getGradientDrawable("#F7CA18", 12));
                txt_15.setText(" ۱۰۰۰۰ سکه \n "
                        + " ۱۵۰۰۰ تومان ");
                layoutMain.addView(txt_15);

                TextView txt_20 = new TextView(BaseActivityMenu.this);
                M.DialogSettings(txt_20);
                G.setBackgroundDrawable(txt_20, G.getGradientDrawable("#D35400", 12));
                txt_20.setText(" ۱۴۰۰۰ سکه \n "
                        + " ۲۰۰۰۰ تومان ");
                layoutMain.addView(txt_20);

                TextView txt_30 = new TextView(BaseActivityMenu.this);
                M.DialogSettings(txt_30);
                G.setBackgroundDrawable(txt_30, G.getGradientDrawable("#CF000F", 12));
                txt_30.setText(" ۲۱۵۰۰ سکه \n "
                        + " ۳۰۰۰۰ تومان ");
                layoutMain.addView(txt_30);

                scroll.addView(layoutMain);
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialog.setContentView(scroll);
                dialog.setCancelable(true);

                layoutMain.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        // SKU_PREMIUM = "coin_0";
                        // iab();
                    }
                });

                clickIAB(txt_1, "coin_1");
                clickIAB(txt_2, "coin_2");
                clickIAB(txt_5, "coin_5");
                clickIAB(txt_7, "coin_7");
                clickIAB(txt_10, "coin_10");
                clickIAB(txt_15, "coin_15");
                clickIAB(txt_20, "coin_20");
                clickIAB(txt_30, "coin_30");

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


    private void clickIAB(TextView txt, final String sku) {
        txt.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                G.sendGoogleEvent("Menu", "dialogIAB", "SKU_PREMIUM : " + sku);

                SKU_PREMIUM = sku;
                iab();
            }
        });
    }


    private void iab() {
        try {
            if (IABHelper.isHelperSetup) {
                Log.i("IAB", "SKU : " + SKU_PREMIUM);
                IABHelper.helper.launchPurchaseFlow(BaseActivityMenu.this, SKU_PREMIUM, RC_REQUEST, onPurchaseFinishedListener);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    protected synchronized void onResume() {
        canClick = true;
        super.onResume();
        hideNavigation();
        if ( !arrayStars.isEmpty()) {
            starsManager();
        }

        if (txtMenuMony != null) {
            //txtMenuMony.setText("" + G.preferences.getInt("COIN", G.COIN_DEFULT));
            txtMenuMony.setText("" + PrefSecure.getInt("COIN", G.COIN_DEFULT));
        }

        if ( !(FlagManager.flagmanager == null)) {
            FlagManager flagmanage = FlagManager.flagmanager;
            flagmanage.flagAnimate(flagmanage.arrayFlag.get(levelLoad - 1));
        }

        //if (G.preferences.getInt("LVL_LOCK", 0) >= 36) {
        if (PrefSecure.getInt("LVL_LOCK", 0) >= 36) {
            showDialogADS("برای باز شدن تمام مراحل یک ویدئو ببینید", 3322);
        }

        if (note != null) {
            //if (G.preferences.getFloat("G_SPELLS", 3) == 0 || (int) (G.preferences.getInt("G_LEVEL", G.DEFULT_LEVEL) / 7.1f) < 10) {
            if (PrefSecure.getFloat("G_SPELLS", 3) == 0 || (int) (PrefSecure.getInt("G_LEVEL", G.DEFULT_LEVEL) / 7.1f) < 10) {
                note.setVisible(true);
            } else {
                note.setVisible(false);
            }
        }

        if (canResumeTapsell && new Random().nextBoolean() && new Random().nextBoolean() && new Random().nextBoolean()) {
            canResumeTapsell = false;
            showVideo(DeveloperInterface.TAPSELL_DIRECT_ADD_REQUEST_CODE);

            G.sendGoogleEvent("Menu", "ForceVideo", "showVideo()");
        }
    }


    @SuppressLint("NewApi")
    private void hideNavigation() {
        if (Build.VERSION.SDK_INT >= 19) { //KITKAT
            int flags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
            this.findViewById(android.R.id.content).setSystemUiVisibility(flags);
        }
    }


    private void intentToClass(final Class<?> pcalss) {
        if (canClick) {
            if (pcalss == BaseActivityGame.class) {
                soundOpenLevel.play();
            }
            canClick = false;
            Intent intent = new Intent(BaseActivityMenu.this, pcalss);
            intent.putExtra("LEVEL", levelLoad);
            makeLevelOption(intent);
            BaseActivityMenu.this.startActivity(intent);
        }
    }


    private void makeLevelOption(Intent intent) {
        new EnemyAttack().enemyAttack(intent, levelLoad, mode);
    }


    @Override
    public void onBackPressed() {
        dialogExit();
        //super.onBackPressed();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (IABHelper.helper != null) {
            IABHelper.helper.dispose();
        }
        IABHelper.helper = null;
    }


    private void dialogExit() {
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                Dialog dialog = new Dialog(BaseActivityMenu.this);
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
                        G.sendGoogleEvent("Menu", "comment", "comment()");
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
        G.sendGoogleEvent("Menu", "Social", "aparat()");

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
        G.sendGoogleEvent("Menu", "Social", "telegram()");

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
        G.sendGoogleEvent("Menu", "Social", "shoko()");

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
        G.sendGoogleEvent("Menu", "Social", "instagram()");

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


    private void showTimeElapsDialog(final long elapsed) {
        if (dialogCanShow) {
            dialogCanShow = false;
            G.HANDLER.post(new Runnable() {

                @Override
                public void run() {
                    final Dialog dialog = new Dialog(BaseActivityMenu.this);

                    LinearLayout layout = new LinearLayout(BaseActivityMenu.this);
                    layout.setOrientation(LinearLayout.VERTICAL);
                    G.setBackgroundDrawable(layout, G.getGradientDrawable("#e6e6e6", 12));

                    final TextView txtAttention = new TextView(BaseActivityMenu.this);
                    txtAttention.setGravity(Gravity.CENTER);
                    txtAttention.setTextColor(android.graphics.Color.parseColor("#CF000F"));
                    txtAttention.setTypeface(Typeface.DEFAULT_BOLD);
                    txtAttention.setTextSize(17);
                    layout.addView(txtAttention);

                    new Thread(new Runnable() {

                        String time = "";


                        @Override
                        public void run() {
                            long myElapsed = elapsed;
                            Log.i("TIME_", "" + myElapsed);
                            while (myElapsed >= 0 && threadCanWork) {
                                try {
                                    int mm = (int) (myElapsed / 60000);
                                    int ss = ((int) (myElapsed % 60000)) / 1000;

                                    Log.i("LOG", "mm : " + mm + " ss : " + ss); // some bug is in there ! not so big And no Important !!
                                    time = mm + ":" + ss;
                                    if (mm < 10) {
                                        time = "0" + mm + ":" + ss;
                                    }
                                    if (ss < 10) {
                                        time = mm + ":" + "0" + ss;
                                    }

                                    G.HANDLER.post(new Runnable() {

                                        @Override
                                        public void run() {
                                            txtAttention.setText(" زمان انتظار تا دریافت ستاره \n " + " " + time + " ");
                                        }
                                    });
                                    Thread.sleep(1000);
                                    myElapsed -= 1000;
                                }
                                catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            }
                            threadCanWork = true;

                            G.HANDLER.post(new Runnable() {

                                @Override
                                public void run() {
                                    dialog.dismiss();
                                    /*
                                    if (G.preferences.getInt("STARS", 0) > 0) {
                                        editor.putInt("STARS", G.preferences.getInt("STARS", 0) - 1);
                                        editor.commit();
                                        starsManager();
                                    }
                                    */
                                }
                            });

                        }
                    }).start();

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

                    layout.setOnClickListener(new OnClickListener() {

                        @Override
                        public void onClick(View v) {
                            threadCanWork = false;
                            dialog.dismiss();
                        }
                    });

                    dialog.setOnDismissListener(new OnDismissListener() {

                        @Override
                        public void onDismiss(DialogInterface dialog) {
                            dialogCanShow = true;
                            hideNavigation();
                        }
                    });
                }
            });
        }
    }


    private void processStarElapsed(final long elapsed) {
        if (processCanWork) {
            processCanWork = false;
            new Thread(new Runnable() {

                @Override
                public void run() {
                    long myElapsed = elapsed;
                    while (myElapsed >= 0) {
                        try {
                            Thread.sleep(1000);
                            myElapsed -= 1000;
                            Log.i("_STAR_", "" + myElapsed);
                        }
                        catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    processCanWork = true;

                    G.HANDLER.post(new Runnable() {

                        @Override
                        public void run() {
                            //if (G.preferences.getInt("STARS", 0) > 0) {
                            if (PrefSecure.getInt("STARS", 0) > 0) {
                                Log.e("_STAR_", "STARS : " + PrefSecure.getInt("STARS", 0));
                                //editor.putInt("STARS", G.preferences.getInt("STARS", 0) - 1);
                                //editor.commit();
                                PrefSecure.put(editor, "STARS", PrefSecure.getInt("STARS", 0) - 1);
                                soundStar.play();
                                starsManager();
                                Log.e("_STAR_", "STARS : " + PrefSecure.getInt("STARS", 0));
                            }
                        }
                    });
                }
            }).start();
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
