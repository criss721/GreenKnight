package com.freestyler.greenknight.criss;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.UUID;
import com.google.analytics.tracking.android.EasyTracker;
import com.google.analytics.tracking.android.MapBuilder;
import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Environment;
import android.os.Handler;
import android.os.Vibrator;
import android.preference.PreferenceManager;
import android.provider.Settings.Secure;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;


/**
 * @author Javad
 * Oct 23, 2016 3:11:22 PM
 */
public class G extends Application {

    public static final int         COIN_DEFULT     = 750;
    public static final int         FIRE_DEFULT     = 10;
    public static final float       DEFULT_SPELLS   = 3;
    public static final float       DEFULT_SPELL    = 1;
    public static final float       DEFULT_GUN      = 8;
    public static final float       DEFULT_SPEED    = 6;
    public static final float       DEFULT_RELIFE   = 8;
    public static final float       DEFULT_GRAB     = 7;
    public static final float       DEFULT_CINEMA   = 3;
    public static final int         DEFULT_LEVEL    = (int) ((DEFULT_SPELL * 3) + DEFULT_GUN + DEFULT_SPEED + DEFULT_RELIFE + DEFULT_GRAB + DEFULT_CINEMA);

    public static final String      DIR_SDCARD      = Environment.getExternalStorageDirectory().getAbsolutePath();
    public static final String      DIR_APP         = DIR_SDCARD + "/freestyler/greenKnight";
    public static final String      DATA_FILE       = DIR_SDCARD + "/freestyler/greenKnight/json.sha1";
    public static final Handler     HANDLER         = new Handler();
    public static SharedPreferences preferences;
    public static LayoutInflater    inflater;
    public static Context           context;
    public static Vibrator          vibre;
    public static PackageInfo       pInfo;
    public static int               iabPermissionId = 0;

    public static String            server;
    public static String            php;

    private static EasyTracker      easyTracker;


    @Override
    public void onCreate() {
        super.onCreate();
        vibre = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        context = getApplicationContext();
        preferences = PreferenceManager.getDefaultSharedPreferences(context);
        inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        easyTracker = EasyTracker.getInstance(context);

        Log.i("UUID", "" + getUUID());
        Log.e("UUID", "" + UUID.randomUUID());

        makeSecureUrls();
        getPakageInfo();
        reportLog();

        new File(DIR_APP).mkdirs();

        iabPermissionId = listIABpermission();
    }


    public static void sendGoogleEvent(String category, String action, String label) {
        easyTracker.send(MapBuilder.createEvent(category, action, label, null).build());
    }


    private int listIABpermission() {
        try {
            PackageManager packageManager = G.context.getPackageManager();
            PackageInfo packageInfo = packageManager.getPackageInfo(G.pInfo.packageName, PackageManager.GET_PERMISSIONS);
            String[] permissions = packageInfo.requestedPermissions;

            for (String per: permissions) {
                if (per.equals("com.farsitel.bazaar.permission.PAY_THROUGH_BAZAAR")) {
                    return 1;
                } else if (per.equals("ir.mservices.market.BILLING")) {
                    return 2;
                } else if (per.equals("ir.tgbs.iranapps.permission.BILLING")) {
                    return 3;
                } else if (per.equals("net.jhoobin.InAppBilling")) {
                    return 4;
                } else if (per.equals("com.hrm.android.market.permission.PAY_THROUGH_MARKET")) {
                    return 5;
                }
            }
            return 0;
        }
        catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }


    public static String getUUID() {
        TelephonyManager telephonyManager = (TelephonyManager) G.context.getSystemService(Context.TELEPHONY_SERVICE);
        WifiManager manager = (WifiManager) G.context.getSystemService(Context.WIFI_SERVICE);
        WifiInfo info = manager.getConnectionInfo();
        String macAddress = info.getMacAddress();

        String imei = telephonyManager.getDeviceId();
        String imsi = telephonyManager.getSubscriberId();
        String androidID = Secure.getString(G.context.getContentResolver(), Secure.ANDROID_ID);
        return imei + "-" + macAddress + "-" + androidID;
    }


    private void makeSecureUrls() {
        php = getResources().getString(R.string.script);
        server = hashServer(getResources().getString(R.string.protocol), getResources().getString(R.string.worldwideweb), getResources().getString(R.string.os),
                getResources().getString(R.string.iran));
    }


    public String hashServer(String http, String www, String os, String domain) {
        ArrayList<String> hash = new ArrayList<String>();
        hash.add(Character.toString((char) 46));
        hash.add(Character.toString((char) 47));
        hash.add(os + (Character.toString((char) 99)));
        return http + www + hash.get(0) + hash.get(2) + hash.get(0) + domain + hash.get(1) + "App" + hash.get(1) + "greenknight" + hash.get(1);
    }


    private void getPakageInfo() {
        try {
            pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
        }
        catch (NameNotFoundException e) {
            e.printStackTrace();
        }
    }


    public static void toast(final String message, final boolean duration) {
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                final Toast toast = new Toast(G.context);

                TextView txtToast = new TextView(G.context);

                GradientDrawable drawable = new GradientDrawable();
                drawable.setColor(android.graphics.Color.parseColor("#FFFFFF"));
                drawable.setShape(GradientDrawable.RECTANGLE);
                drawable.setStroke(4, android.graphics.Color.parseColor("#000000"));
                drawable.setCornerRadius(8);

                G.setBackgroundDrawable(txtToast, drawable);
                txtToast.setTextColor(Color.parseColor("#000000"));
                txtToast.setGravity(Gravity.CENTER);
                txtToast.setTypeface(Typeface.DEFAULT_BOLD);
                txtToast.setTextSize(18);
                txtToast.setText(" " + message + " ");
                toast.setView(txtToast);

                toast.setDuration((duration) ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT);
                toast.show();

                G.HANDLER.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        toast.cancel();
                    }
                }, 2000);
            }
        });
    }


    public static GradientDrawable getGradientDrawable(String color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(android.graphics.Color.parseColor(color));
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(radius);
        return drawable;
    }


    @SuppressLint("NewApi")
    @SuppressWarnings("deprecation")
    public static void setBackgroundDrawable(View View, GradientDrawable bgDrawable) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.JELLY_BEAN) {
            View.setBackgroundDrawable(bgDrawable);
        } else {
            View.setBackground(bgDrawable);
        }
    }


    public static void reportLog() {
        try {
            File file = new File(G.DIR_APP + "/log.txt");
            if (file != null) {
                if (file.length() > (2 * 1024 * 1024)) {
                    file.delete();
                }
            }
            String cmd = "logcat -f " + G.DIR_APP + "/log.txt";
            Runtime.getRuntime().exec(cmd);
        }
        catch (IOException e) {
            Log.e("A.funny", "can't report log");
            e.printStackTrace();
        }
    }
}
