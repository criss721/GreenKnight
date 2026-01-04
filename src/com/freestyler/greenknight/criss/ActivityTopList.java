package com.freestyler.greenknight.criss;

import java.io.IOException;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Connection.Method;
import org.jsoup.Connection.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import com.google.analytics.tracking.android.EasyTracker;
import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.animation.Animation;
import android.view.animation.Animation.AnimationListener;
import android.view.animation.TranslateAnimation;
import android.widget.AbsListView;
import android.widget.AbsListView.OnScrollListener;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;


/**
 * @author Javad
 * Nov 9, 2016 1:24:55 PM
 */
public class ActivityTopList extends Activity {

    ArrayList<StructValues> arrayStruct  = new ArrayList<StructValues>();

    private LinearLayout    btnFloat;
    private ListView        listView;

    private AdapterTopList  adapter;
    private boolean         float_status = true;
    private boolean         canGetData   = true;
    private String          type         = "game_kill";
    private String          part         = "0";
    private int             firstItem    = 0;
    private int             listColor    = 0;
    private boolean         team         = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_toplist_navigation);

        btnFloat = (LinearLayout) findViewById(R.id.lytTopNavigation);
        listView = (ListView) findViewById(R.id.listView);

        getTopList();
        AnimateBtnFloatOnListScroll();
        btnFloatManager();
    }


    private void btnFloatManager() {
        TextView txtAttack = (TextView) findViewById(R.id.txtAttack);
        TextView txtMony = (TextView) findViewById(R.id.txtMony);
        TextView txtPlay = (TextView) findViewById(R.id.txtPlay);
        final TextView txtClans = (TextView) findViewById(R.id.txtClans);

        onFloatBtnClick(txtAttack, "game_kill", 0);
        onFloatBtnClick(txtMony, "game_mony", 1);
        onFloatBtnClick(txtPlay, "game_play", 2);

        txtClans.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                G.sendGoogleEvent("TopList", "txtClans", "TeamClick");

                team = (team) ? false : true;
                txtClans.setText((team) ? "نمایش بازیکنان" : "نمایش تیم ها");
                listColor = 0;
                type = "game_kill";
                arrayStruct.clear();
                firstItem = 0;
                part = "0";
                getTopList();
            }
        });
    }


    private void onFloatBtnClick(TextView txtView, final String pType, final int pList) {
        txtView.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                G.sendGoogleEvent("TopList", "onFloatBtnClick", "pType : " + pType);

                listColor = pList;
                type = pType;
                arrayStruct.clear();
                firstItem = 0;
                part = "0";
                getTopList();
            }
        });
    }


    private void makeList() {
        G.HANDLER.post(new Runnable() {

            @Override
            public void run() {
                adapter = new AdapterTopList(ActivityTopList.this, arrayStruct, listColor, team);
                listView.setAdapter(adapter);
                adapter.notifyDataSetChanged();
                listView.setSelection(firstItem);
                canGetData = true;
            }
        });
    }


    private void getTopList() {
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    String action = (team) ? "lastteam" : "last";
                    type = (team) ? type.replace("game", "team") : type;

                    Response response = Jsoup.connect(G.server + "game" + G.php)
                                             .ignoreContentType(true)
                                             .userAgent("Mozilla/5.0 (Windows NT 6.1; Win64; x64; rv:25.0) Gecko/20100101 Firefox/25.0")
                                             .referrer("http://www.bing.com")
                                             .timeout(5000).followRedirects(true)
                                             .method(Method.POST)
                                             .data("action", action)
                                             .data("type", type)
                                             .data("part", part)
                                             .execute();

                    Document doc = response.parse();

                    Log.i("TOPLIST", doc.body().text());

                    if (team) {
                        teamData(doc.body().text());
                    } else {
                        userData(doc.body().text());
                    }

                    Log.e("LIST", "" + part);

                    makeList();
                }
                catch (IOException e) {
                    canGetData = true;
                    e.printStackTrace();
                    G.sendGoogleEvent("TopList", "Exception", "getTopList");
                }

            }
        }).start();
    }


    private void teamData(String data) {
        try {
            JSONObject allObject = new JSONObject(data);
            JSONObject object = allObject.getJSONObject("all_object");
            part = object.getString("part");
            JSONArray arrayName = object.getJSONArray("name");
            JSONArray arrayKill = object.getJSONArray("kill");
            JSONArray arrayHurt = object.getJSONArray("hurt");
            JSONArray arrayMony = object.getJSONArray("mony");
            JSONArray arrayPlay = object.getJSONArray("play");
            JSONArray arrayWin = object.getJSONArray("win");
            JSONArray arrayLose = object.getJSONArray("lose");
            JSONArray arrayLeader = object.getJSONArray("leader");
            JSONArray arrayCount = object.getJSONArray("count");

            for (int i = 0; i < arrayName.length(); i++) {
                StructValues struct = new StructValues();
                struct.teamName = (arrayName.getString(i).equals("null")) ? "بدون اسم" : arrayName.getString(i);
                struct.teamKill = (arrayKill.getString(i).equals("null")) ? "0" : arrayKill.getString(i);
                struct.teamHurt = (arrayHurt.getString(i).equals("null")) ? "0" : arrayHurt.getString(i);
                struct.teamMony = (arrayMony.getString(i).equals("null")) ? "0" : arrayMony.getString(i);
                struct.teamPlay = (arrayPlay.getString(i).equals("null")) ? "0" : arrayPlay.getString(i);
                struct.teamWin = (arrayWin.getString(i).equals("null")) ? "0" : arrayWin.getString(i);
                struct.teamLose = (arrayLose.getString(i).equals("null")) ? "0" : arrayLose.getString(i);
                struct.teamLeader = (arrayLeader.getString(i).equals("null")) ? "" : arrayLeader.getString(i);
                struct.teamCount = (arrayCount.getString(i).equals("null")) ? "" : arrayCount.getString(i);

                arrayStruct.add(struct);
            }

            JSONArray playerObject = object.getJSONArray("player");
            Log.i("PLAYER", "" + playerObject.get(0));

            for (int i = 0; i < playerObject.length(); i++) {
                JSONArray playerJson = playerObject.getJSONObject(i).getJSONArray("player");
                JSONArray killJson = playerObject.getJSONObject(i).getJSONArray("kill");
                JSONArray hurtJson = playerObject.getJSONObject(i).getJSONArray("hurt");
                JSONArray monyJson = playerObject.getJSONObject(i).getJSONArray("mony");
                JSONArray playJson = playerObject.getJSONObject(i).getJSONArray("play");
                JSONArray imgJson = playerObject.getJSONObject(i).getJSONArray("img");
                JSONArray winJson = playerObject.getJSONObject(i).getJSONArray("win");
                JSONArray loseJson = playerObject.getJSONObject(i).getJSONArray("lose");
                JSONArray descJson = playerObject.getJSONObject(i).getJSONArray("desc");
                JSONArray uuidJson = playerObject.getJSONObject(i).getJSONArray("uuid");

                Log.e("TEAM", "kill : " + killJson);

                for (int j = 0; j < playerJson.length(); j++) {
                    arrayStruct.get(i).team_player.add(playerJson.getString(j));
                    arrayStruct.get(i).team_kill.add(killJson.getString(j));
                    arrayStruct.get(i).team_hurt.add(hurtJson.getString(j));
                    arrayStruct.get(i).team_money.add(monyJson.getString(j));
                    arrayStruct.get(i).team_play.add(playJson.getString(j));
                    arrayStruct.get(i).team_img.add(imgJson.getString(j));
                    arrayStruct.get(i).team_win.add(winJson.getString(j));
                    arrayStruct.get(i).team_lose.add(loseJson.getString(j));
                    String desc = ((descJson.getString(j).equals("null") ? "" : descJson.getString(j)));
                    arrayStruct.get(i).team_desc.add(desc);
                    arrayStruct.get(i).team_uuid.add(uuidJson.getString(j));
                }
            }
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
    }


    private void userData(String data) {
        try {
            JSONObject allObject = new JSONObject(data);
            JSONObject object = allObject.getJSONObject("all_object");
            part = object.getString("part");
            JSONArray arrayName = object.getJSONArray("name");
            JSONArray arrayKill = object.getJSONArray("kill");
            JSONArray arrayHurt = object.getJSONArray("hurt");
            JSONArray arrayMony = object.getJSONArray("mony");
            JSONArray arrayPlay = object.getJSONArray("play");
            JSONArray arrayImg = object.getJSONArray("img");
            JSONArray arrayWin = object.getJSONArray("win");
            JSONArray arrayLose = object.getJSONArray("lose");
            JSONArray arrayTeam = object.getJSONArray("team");
            JSONArray arrayDesc = object.getJSONArray("desc");
            JSONArray arrayTime = object.getJSONArray("time");
            JSONArray arrayUUID = object.getJSONArray("uuid");

            for (int i = 0; i < arrayName.length(); i++) {
                StructValues struct = new StructValues();
                struct.userName = (arrayName.getString(i).equals("null")) ? "بدون اسم" : arrayName.getString(i);
                struct.userKill = (arrayKill.getString(i).equals("null")) ? "0" : arrayKill.getString(i);
                struct.userHurt = (arrayHurt.getString(i).equals("null")) ? "0" : arrayHurt.getString(i);
                struct.userMony = (arrayMony.getString(i).equals("null")) ? "0" : arrayMony.getString(i);
                struct.userPlay = (arrayPlay.getString(i).equals("null")) ? "0" : arrayPlay.getString(i);
                struct.userWin = (arrayWin.getString(i).equals("null")) ? "0" : arrayWin.getString(i);
                struct.userLose = (arrayLose.getString(i).equals("null")) ? "0" : arrayLose.getString(i);
                struct.userTeam = (arrayTeam.getString(i).equals("null")) ? "" : arrayTeam.getString(i);
                struct.userImg = (arrayImg.getString(i).equals("null")) ? "" : arrayImg.getString(i);
                struct.userDesc = (arrayDesc.getString(i).equals("null")) ? "" : arrayDesc.getString(i);
                struct.userTime = (arrayTime.getString(i).equals("null")) ? "" : arrayTime.getString(i);
                struct.userUUID = (arrayUUID.getString(i).equals("null")) ? "" : arrayUUID.getString(i);

                arrayStruct.add(struct);
            }
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
    }


    private void AnimateBtnFloatOnListScroll() {
        listView.setOnScrollListener(new OnScrollListener() {

            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {

            }

            int lastItem = 0;


            @Override
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                AnimateFloatHelper(firstVisibleItem, lastItem);
                lastItem = firstVisibleItem;
                //------------------------------ < Animate BtnFloat
                //------------------------------ > Lazy List
                int lastItem = firstVisibleItem + visibleItemCount;
                firstItem = firstVisibleItem;
                if (adapter != null) {
                    if (lastItem == adapter.getCount() && adapter.getCount() > 0) {
                        if (canGetData && !part.equals("end")) {
                            canGetData = false;
                            Log.e("TOPLIST", "Need Update");
                            getTopList();
                        }
                    }
                }
            }
        });
    }


    private void AnimateFloatHelper(int firstVisibleItem, int lastItem) {
        if (firstVisibleItem > lastItem) {
            if (float_status) {
                float_status = false;
                AnimateFloat(float_status);
            }
        } else if (firstVisibleItem < lastItem) {
            if ( !float_status) {
                float_status = true;
                AnimateFloat(float_status);
            }
        }
    }


    private void AnimateFloat(boolean bool) {
        int screenHeight = G.context.getResources().getDisplayMetrics().heightPixels;

        final TranslateAnimation slideUpFromDown = new TranslateAnimation(0, 0, screenHeight, 0);
        TranslateAnimation slideToDown = new TranslateAnimation(0, 0, 0, screenHeight);
        slideUpFromDown.setDuration(750);
        slideToDown.setDuration(1500);

        slideToDown.setAnimationListener(new AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {}


            @Override
            public void onAnimationRepeat(Animation animation) {}


            @Override
            public void onAnimationEnd(Animation animation) {
                btnFloat.setVisibility(View.GONE);
            }
        });

        slideUpFromDown.setAnimationListener(new AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {
                btnFloat.setVisibility(View.VISIBLE);
            }


            @Override
            public void onAnimationRepeat(Animation animation) {}


            @Override
            public void onAnimationEnd(Animation animation) {}
        });

        if (bool) {
            btnFloat.startAnimation(slideUpFromDown);
        } else {
            btnFloat.startAnimation(slideToDown);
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
