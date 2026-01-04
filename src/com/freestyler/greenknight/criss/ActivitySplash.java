package com.freestyler.greenknight.criss;

import java.io.IOException;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Connection.Method;
import org.jsoup.Connection.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import com.google.analytics.tracking.android.EasyTracker;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager.NameNotFoundException;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TextView;
import ir.tapsell.tapsellvideosdk.developer.DeveloperInterface;


/**
 * @author Javad
 * Oct 23, 2016 3:12:44 PM
 */
public class ActivitySplash extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        DeveloperInterface.getInstance(this).init("mdsojgdpfnkskfqatjfseeoksbmkmbblengjjdjbnlmlqtllgdmecacltdmgsghfcqodgs", this);
        // adward();
        // setUpGdAd();
        chekServer();
        G.sendGoogleEvent("Splash", "MarketId", "" + G.iabPermissionId);
    }


    private void chekServer() {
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
                                             .data("action", "reg")
                                             .data("uuid", G.getUUID())
                                             .data("vcode", "" + vCode())
                                             .data("market", "" + G.iabPermissionId)
                                             .data("root", (RootUtil.isDeviceRooted()) ? "1" : "0")
                                             .execute();

                    Document doc = response.parse();
                    Log.i("REG", "" + doc.body().text());
                    JSONObject jObject = new JSONObject(doc.body().text());
                    jObject.getString("reg");
                    int status = jObject.getInt("status");
                    int vcod = jObject.getInt("vcod");
                    String descMain = jObject.getString("descmain");
                    String descDl = jObject.getString("descdl");

                    if (status == 0) {
                        intentToClass();
                    } else if (status == 1 || status == 2) {
                        if (vcod > vCode()) {
                            showDialog(descMain, descDl, status);
                        } else {
                            intentToClass();
                        }
                    } else if (status == 3) {
                        showDialog(descMain, descDl, status);
                    }

                }
                catch (IOException e) {
                    e.printStackTrace();
                    G.sendGoogleEvent("Splash", "ConnectionError", "Splash Offline");
                    G.toast("ارتباط برقرار نشد", false);
                    intentToClass();
                }
                catch (JSONException e) {
                    G.sendGoogleEvent("Splash", "Exception", "JSONException");
                    e.printStackTrace();
                }
            }
        }).start();
    }


    private void intentToClass() {
        G.HANDLER.postDelayed(new Runnable() {

            @Override
            public void run() {
                //Intent intent = new Intent(ActivitySplash.this, BaseActivityMenu.class);
                Intent intent = new Intent(ActivitySplash.this, BaseActivityHome.class);
                ActivitySplash.this.startActivity(intent);
                ActivitySplash.this.finish();
            }
        }, 500);
    }


    private int vCode() {
        int verCode = 0;
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            verCode = pInfo.versionCode;
        }
        catch (NameNotFoundException e) {
            e.printStackTrace();
        }
        return verCode;
    }


    private void showDialog(final String descMain, final String descDl, final int status) {
        G.sendGoogleEvent("Splash", "showDialog", "Status : " + status);
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                final Dialog dialog = new Dialog(ActivitySplash.this);

                LinearLayout layout = new LinearLayout(ActivitySplash.this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(8, 8, 8, 8);
                G.setBackgroundDrawable(layout, G.getGradientDrawable("#FFFFFF", 17));

                TextView txtMain = new TextView(ActivitySplash.this);
                DialogSettings(txtMain);
                txtMain.setTextSize(18);
                txtMain.setText(descMain);
                txtMain.setTextColor(Color.parseColor("#1F3A93"));
                layout.addView(txtMain);

                TextView txtDesc = new TextView(ActivitySplash.this);
                G.setBackgroundDrawable(txtDesc, G.getGradientDrawable("#CF000F", 17));
                DialogSettings(txtDesc);
                txtDesc.setTextSize(17);
                txtDesc.setText(descDl);
                txtDesc.setTextColor(Color.parseColor("#FFFFFF"));
                layout.addView(txtDesc);

                final TextView txtCancel = new TextView(ActivitySplash.this);
                G.setBackgroundDrawable(txtCancel, G.getGradientDrawable("#1E824C", 17));
                DialogSettings(txtCancel);
                txtCancel.setTextSize(17);
                txtCancel.setText(descDl);
                txtCancel.setTextColor(Color.parseColor("#FFFFFF"));
                layout.addView(txtCancel);

                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                // dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
                dialog.setContentView(layout);
                dialog.setCancelable(false);
                dialog.show();

                switch (status) {
                    case 1:
                        txtCancel.setText("ورود به بازی");
                        break;
                    case 2:
                        txtCancel.setVisibility(View.GONE);
                        break;
                    case 3:
                        txtCancel.setVisibility(View.GONE);
                        break;
                }

                txtDesc.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        switch (status) {
                            case 1:
                                openLink();
                                break;
                            case 2:
                                openLink();
                                break;
                            case 3:
                                System.exit(0);
                                break;
                        }

                    }
                });

                txtCancel.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                        switch (status) {
                            case 1:
                                intentToClass();
                                break;
                            case 2:
                                System.exit(0);
                                break;
                        }
                    }
                });
            }
        });
    }


    private void DialogSettings(View view) {
        int height = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48, ActivitySplash.this.getResources().getDisplayMetrics());
        view.setLayoutParams((new LayoutParams(LayoutParams.MATCH_PARENT, height)));
        ViewGroup.MarginLayoutParams viewParam = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        viewParam.setMargins(2, 2, 2, 2);

        ((TextView) view).setGravity(Gravity.CENTER);
        ((TextView) view).setTextColor(android.graphics.Color.parseColor("#FFFFFF"));
        ((TextView) view).setTypeface(Typeface.DEFAULT_BOLD);
        ((TextView) view).setTextSize(16);
    }


    public void openLink() {
        String appUrl = "";
        String pakage = "";
        String action = Intent.ACTION_VIEW;
        switch (G.iabPermissionId) {
            case 1:
                appUrl = "https://cafebazaar.ir/app/";
                pakage = "com.farsitel.bazaar";
                action = Intent.ACTION_VIEW;
                break;
            case 2:
                appUrl = "https://myket.ir/app/";
                pakage = "ir.mservices.market";
                action = Intent.ACTION_VIEW;
                break;
            case 3:
                appUrl = "iranapps://app/";
                pakage = "ir.tgbs.android.iranapp";
                action = Intent.ACTION_VIEW;
                break;
            case 4:
                appUrl = "jhoobin://search?q=";
                pakage = null;//"net.jhoobin.jhub";
                break;
            default:
                appUrl = "https://cafebazaar.ir/app/";
                pakage = "com.farsitel.bazaar";
                break;
        }
        Intent intent = new Intent(action, Uri.parse(appUrl + G.pInfo.packageName));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setPackage(pakage);
        try {
            getApplicationContext().startActivity(intent);
        }
        catch (Exception ex) {
            intent = new Intent(Intent.ACTION_VIEW);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setPackage(null);
            intent.setData(Uri.parse(appUrl + G.pInfo.packageName));
            G.context.startActivity(intent);
        }
    }


    @SuppressLint("NewApi")
    @Override
    protected void onResume() {
        super.onResume();
        if (Build.VERSION.SDK_INT >= 19) { //KITKAT
            int flags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
            this.findViewById(android.R.id.content).setSystemUiVisibility(flags);
        }
    }


    private void adward() {
        /*
        Adward.getInstance().init("1f996b3cb516353dac0f8437353c18bc", getApplicationContext());
        Adward.getInstance().setTestMode(true);
        
        Adward.getInstance().showVideoAd(ActivitySplash.this);
        Adward.getInstance().showVideoAd(ActivitySplash.this, new VideoListener() {
        
            @Override
            public void OnVideoCompleted() {
                Log.i("DGAD", "OK");
            }
        
        
            @Override
            public void OnVideoReadFailed() {
                Log.i("DGAD", "FAILED");
            }
        
        
            @Override
            public void OnNoVideo() {
                Log.i("DGAD", "OnNoVideo");
            }
        });
        /*
        Adward.getInstance().showInterstitialAd(ActivitySplash.this);
        Adward.getInstance().showInterstitialAd(ActivitySplash.this, new InterstitialListener() {
        
            @Override
            public void onNoData() {
                // TODO Auto-generated method stub
        
            }
        
        
            @Override
            public void onAdLoaded() {
                // TODO Auto-generated method stub
        
            }
        
        
            @Override
            public void onAdFailedToLoad() {
                // TODO Auto-generated method stub
        
            }
        
        
            @Override
            public void onAdDisplayed() {
                // TODO Auto-generated method stub
        
            }
        
        
            @Override
            public void onAdClosed() {
                // TODO Auto-generated method stub
        
            }
        });
        */
    }


    private void setUpGdAd() {
        /*
        Dgad.initVideo(ActivitySplash.this);
        // Dgad.setTest(true);
        Dgad.cancelableVideo(ActivitySplash.this, true, "اگر خارج شوید درخواست انجام نمی شود");
        
        Dgad.setOnAvailableVideoListener(ActivitySplash.this, new OnAvailableVideoListener() {
        
            @Override
            public void onResponse(boolean isAvailable) {
                Log.i("DGAD", "AVAILABLE");
                if (Dgad.isReadyVideoToShow(ActivitySplash.this)) {
                    Dgad.showVideo(ActivitySplash.this);
                } else {
                    Log.e("DGAD", "NOT READY TO SHOW");
                }
            }
        });
        
        Dgad.setOnVideoDownloadCompleteListener(ActivitySplash.this, new OnVideoDownloadCompleteListener() {
        
            @Override
            public void onResponse(boolean isReady) {
                Log.i("DGAD", "DOWNLOADED");
                if (Dgad.isReadyVideoToShow(ActivitySplash.this)) {
                    Dgad.showVideo(ActivitySplash.this);
                } else {
                    Log.e("DGAD", "NOT READY TO SHOW");
                }
            }
        });
        */
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        /*
        if (requestCode == Dgad.DGAD_REQUEST_CODE) {
            if (resultCode == Dgad.DGAD_RESULT_OK) {
                Log.i("DGAD", "OK");
            } else if (resultCode == Dgad.DGAD_RESULT_FAILED) {
                Log.i("DGAD", "FAILED");
            } else if (resultCode == Dgad.DGAD_RESULT_USER_CANCEL) {
                Log.i("DGAD", "USER CANCEL");
            }
            //resultCode:
            //Dgad.DGAD_RESULT_OK
            //Dgad.DGAD_RESULT_FAILED
            //Dgad.DGAD_RESULT_USER_CANCEL
        }
        */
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
