package com.freestyler.greenknight.multiplayer;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Random;
import org.andengine.engine.camera.SmoothCamera;
import org.andengine.engine.options.EngineOptions;
import org.andengine.engine.options.ScreenOrientation;
import org.andengine.engine.options.resolutionpolicy.RatioResolutionPolicy;
import org.andengine.entity.IEntity;
import org.andengine.entity.scene.IOnSceneTouchListener;
import org.andengine.entity.scene.Scene;
import org.andengine.entity.scene.background.Background;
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
import org.andengine.ui.activity.LayoutGameActivity;
import org.andengine.util.IDisposable.AlreadyDisposedException;
import org.andengine.util.SAXUtils;
import org.andengine.util.debug.Debug;
import org.andengine.util.level.IEntityLoader;
import org.andengine.util.level.LevelLoader;
import org.andengine.util.level.constants.LevelConstants;
import org.xml.sax.Attributes;
import com.freestyler.greenknight.criss.EnemyAttack;
import com.freestyler.greenknight.criss.G;
import com.freestyler.greenknight.criss.MyColor;
import com.freestyler.greenknight.criss.R;
import com.google.analytics.tracking.android.EasyTracker;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;


/**
 * @author Javad
 * Jan 28, 2017 5:08:16 PM
 */
public class MultiPlayerActivity extends LayoutGameActivity {

    public static final int   WIDTH    = 800;
    public static final int   HEIGHT   = 480;
    public static final int[] MAP_AREA = new int[2];
    public Scene              scene;
    public SmoothCamera       camera;
    private TMXTiledMap       mTMXTiledMap;
    private TMXLayer          tmxLayer;
    public int                level    = 1;
    public boolean            mode     = false;
    public int                star     = 1;

    private TextView          hardPoint;
    private SeekBar           seekBar;


    @Override
    protected int getLayoutID() {
        return R.layout.activity_multiplayer;
    }


    @Override
    protected int getRenderSurfaceViewID() {
        return R.id.rendersurfaceview;
    }


    @Override
    public EngineOptions onCreateEngineOptions() {
        camera = new SmoothCamera(0, 0, WIDTH, HEIGHT, 0, 0, 0);
        return new EngineOptions(true, ScreenOrientation.LANDSCAPE_FIXED, new RatioResolutionPolicy(WIDTH, HEIGHT), camera);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        findViewAndSetOption();
        makeList();
    }


    @Override
    public void onCreateResources(OnCreateResourcesCallback pOnCreateResourcesCallback) throws Exception {
        pOnCreateResourcesCallback.onCreateResourcesFinished();
    }


    @Override
    public void onCreateScene(OnCreateSceneCallback pOnCreateSceneCallback) throws Exception {
        scene = new Scene();

        scene.setBackground(new Background(0.93f, 0.93f, 0.93f));

        readGameLevelFile("1");
        manageTouchScene();

        pOnCreateSceneCallback.onCreateSceneFinished(scene);
    }


    @Override
    public void onPopulateScene(Scene pScene, OnPopulateSceneCallback pOnPopulateSceneCallback) throws Exception {
        pOnPopulateSceneCallback.onPopulateSceneFinished();
    }


    private void makeList() {
        ListView listView = (ListView) findViewById(R.id.lstMultiPlayerListView);

        ArrayList<StructValues> struct = new ArrayList<StructValues>();

        for (int i = 0; i < 12; i++) {
            StructValues value = new StructValues();
            value.url = "";
            struct.add(value);
        }
        AdapterListMap adapter = new AdapterListMap(MultiPlayerActivity.this, struct);
        listView.setAdapter(adapter);
        adapter.notifyDataSetChanged();
    }

    String ip = "0.0.0.0";


    @SuppressLint("DefaultLocale")
    private void findViewAndSetOption() {
        try {
            WifiManager wm = (WifiManager) getSystemService(WIFI_SERVICE);
            int ipAddress = wm.getConnectionInfo().getIpAddress();
            ip = String.format("%d.%d.%d.%d", (ipAddress & 0xff), (ipAddress >> 8 & 0xff), (ipAddress >> 16 & 0xff), (ipAddress >> 24 & 0xff));
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        final TextView txtIP = (TextView) findViewById(R.id.txtMultiPlayerIp);
        txtIP.setText("آدرس شما برای میزبانی" + " : " + ip);

        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                txtIP.setSelected(true);
            }
        });

        TextView server = (TextView) findViewById(R.id.txtMultiPlayerServer);
        TextView client = (TextView) findViewById(R.id.txtMultiPlayerClient);
        TextView download = (TextView) findViewById(R.id.txtMultiPlayerDownload);
        hardPoint = (TextView) findViewById(R.id.txtMultiPlayerHardPoint);
        seekBar = (SeekBar) findViewById(R.id.MultiPlayerSeekBar);
        final CheckBox chk = (CheckBox) findViewById(R.id.chkMultiPlayerEasy);

        seekBar.setMax(36);

        randomHardPoint();

        seekBar.setOnSeekBarChangeListener(new OnSeekBarChangeListener() {

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}


            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}


            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                hardPoint.setText("درجه سختی " + progress);
                star = progress;
                if (star == 0) {
                    star = 1;
                }
            }
        });

        G.setBackgroundDrawable(server, G.getGradientDrawable(MyColor.RED, 12));
        G.setBackgroundDrawable(client, G.getGradientDrawable(MyColor.BLUE_3, 12));
        G.setBackgroundDrawable(download, G.getGradientDrawable(MyColor.GREEN, 12));

        server.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                G.sendGoogleEvent("MultiPlayer", "Server/Client", "server");

                intentAsServer(ip);
            }
        });
        client.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                G.sendGoogleEvent("MultiPlayer", "Server/Client", "client");

                Intent intent = new Intent(MultiPlayerActivity.this, MultiPlayerGame.class);
                MultiPlayerActivity.this.startActivity(intent);
            }
        });
        download.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                G.sendGoogleEvent("MultiPlayer", "download", "downloadClick");

                G.toast("دانلود مپ در نسخه بعدی قرار داده خواهد شد", true);
            }
        });
        chk.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                if (chk.isChecked()) {
                    mode = true;
                } else {
                    mode = false;
                }

                G.sendGoogleEvent("MultiPlayer", "EaseMod", "mode : " + mode);
            }
        });
    }


    public void randomHardPoint() {
        int point = new Random().nextInt(36) + 1;

        seekBar.setProgress(point);
        hardPoint.setText("درجه سختی " + point);
        star = point;
    }


    private void intentAsServer(String ip) {
        Intent intent = new Intent(MultiPlayerActivity.this, MultiPlayerGame.class);

        int mLevel = star / 3;
        float fStar = star / 3.0f;
        float pStar = fStar - mLevel;

        Log.d("flag", "star : " + star + " iStar : " + mLevel + " fStar  : " + fStar + " pStar : " + pStar);

        int mStar = 0;
        if (pStar == 0) {
            mStar = 3;
        } else if (pStar < 0.5f) {
            mStar = 1;
            if (mLevel < 12) {
                mLevel += 1;
            }
        } else if (pStar > 0.5f) {
            mStar = 2;
            if (mLevel < 12) {
                mLevel += 1;
            }
        }

        Log.e("flag", "star : " + star + " mLevel : " + mLevel + " pStar  : " + pStar + " mStar : " + mStar);
        new EnemyAttack().enemyAttack(intent, mLevel, (mode) ? 1 : 3, mStar);
        intent.putExtra("LEVEL", level);
        intent.putExtra("IP", ip);
        /*
        intent.putExtra("ENEMY", new int[]{ 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000 });
        intent.putExtra("KILL", (new Random().nextBoolean() ? 500 : 750));
        intent.putExtra("TIMER", new float[]{ 19.0f, 11.0f,
                29.0f, 17.0f,
                23.0f, 31.0f,
                41.0f, 37.0f });
                */
        MultiPlayerActivity.this.startActivity(intent);
    }


    private void manageTouchScene() {
        //camera.setBounds(0, 0, MAP_AREA[0], MAP_AREA[1]);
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
                }
                return false;
            }
        });
    }


    public void readGameLevelFile(String level) {
        LevelLoader levelLoader = new LevelLoader();
        levelLoader.setAssetBasePath("level/");

        levelLoader.registerEntityLoader(LevelConstants.TAG_LEVEL, new IEntityLoader() { // Determine Map File

            @Override
            public IEntity onLoadEntity(final String pEntityName, final Attributes pAttributes) {
                String map = SAXUtils.getAttributeOrThrow(pAttributes, "map");
                MAP_AREA[0] = SAXUtils.getIntAttributeOrThrow(pAttributes, "width");
                MAP_AREA[1] = SAXUtils.getIntAttributeOrThrow(pAttributes, "height");
                TMXMAP(map);
                camera.setBounds(0, 0, MAP_AREA[0], MAP_AREA[1]);
                return scene;
            }
        });

        try {
            levelLoader.loadLevelFromAsset(getAssets(), level + ".lvl");
            //File file = new File(G.DIR_APP + "/" + level + ".lvl");
            //InputStream targetStream = new FileInputStream(file);
            //   levelLoader.loadLevelFromStream(targetStream);
        }
        catch (Exception e) {
            //   e.printStackTrace();
        }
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

        for (int i = 0; i < scene.getChildCount(); i++) {
            final IEntity entity = scene.getChildByIndex(i);
            mEngine.runOnUpdateThread(new Runnable() {

                @Override
                public void run() {
                    scene.detachChild(entity);
                    try {
                        entity.dispose();
                    }
                    catch (AlreadyDisposedException e) {}
                    System.gc();
                }
            });
        }

        tmxLayer = mTMXTiledMap.getTMXLayers().get(0);
        scene.attachChild(tmxLayer);
        Log.i("SIZE", "" + scene.getChildCount());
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
