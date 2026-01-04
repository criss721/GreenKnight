package com.freestyler.greenknight.criss;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Connection.Method;
import org.jsoup.Connection.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import com.google.analytics.tracking.android.EasyTracker;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMap.OnInfoWindowClickListener;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.util.Log;


/**
 * @author Javad
 * Dec 30, 2016 8:50:22 PM
 */
public class ActivityWorld extends FragmentActivity {

    private GoogleMap               map;
    private ArrayList<StructValues> arrayStructs = new ArrayList<StructValues>();
    private ArrayList<Marker>       arrayMarkers = new ArrayList<Marker>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_world);

        G.sendGoogleEvent("World", "onCreate", "onCreate");

        map = ((SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map)).getMap();
        CameraPosition position = CameraPosition.builder()
                                                .target(new LatLng(32.838548, 52.625606))
                                                .zoom(4.85f)
                                                .build();

        map.animateCamera(CameraUpdateFactory.newCameraPosition(position));
        map.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        //map.getUiSettings().setZoomGesturesEnabled(false);
        map.getUiSettings().setZoomControlsEnabled(false);

        map.setMyLocationEnabled(true);
        // map.getMyLocation();

        map.setOnInfoWindowClickListener(new OnInfoWindowClickListener() {

            @Override
            public void onInfoWindowClick(Marker marker) {
                G.sendGoogleEvent("World", "OnInfoWindowClick", "Click");

                new M().dialogUser(ActivityWorld.this, arrayStructs.get(arrayMarkers.indexOf(marker)), null);
            }
        });

        getRandomUser();
    }


    private void getRandomUser() {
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
                                             .data("action", "randomuser")
                                             .execute();

                    Document doc = response.parse();

                    Log.i("RANDOM", doc.body().text());

                    JSONArray jsonArray = new JSONArray(doc.body().text());
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = (jsonArray.getJSONObject(i));
                        StructValues struct = new StructValues();

                        struct.userName = (jsonObject.getString("name").equals("null")) ? "بدون اسم" : jsonObject.getString("name");
                        struct.userKill = (jsonObject.getString("kill").equals("null")) ? "0" : jsonObject.getString("kill");
                        struct.userHurt = (jsonObject.getString("hurt").equals("null")) ? "0" : jsonObject.getString("hurt");
                        struct.userMony = (jsonObject.getString("mony").equals("null")) ? "0" : jsonObject.getString("mony");
                        struct.userPlay = (jsonObject.getString("play").equals("null")) ? "0" : jsonObject.getString("play");
                        struct.userWin = (jsonObject.getString("win").equals("null")) ? "0" : jsonObject.getString("win");
                        struct.userLose = (jsonObject.getString("lose").equals("null")) ? "0" : jsonObject.getString("lose");
                        struct.userTeam = (jsonObject.getString("team").equals("null")) ? "ندارد" : jsonObject.getString("team");
                        struct.userImg = (jsonObject.getString("img").equals("null")) ? "" : jsonObject.getString("img");
                        struct.userDesc = (jsonObject.getString("desc").equals("null")) ? "" : jsonObject.getString("desc");
                        struct.userTime = (jsonObject.getString("time").equals("null")) ? "" : jsonObject.getString("time");
                        struct.userUUID = (jsonObject.getString("uuid").equals("null")) ? "" : jsonObject.getString("uuid");

                        arrayStructs.add(struct);
                    }

                    G.HANDLER.post(new Runnable() {

                        @Override
                        public void run() {
                            randromMark();
                        }
                    });

                }
                catch (IOException e) {
                    G.toast("ارتباط برقرار نشد", true);
                    e.printStackTrace();
                }
                catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }


    private void randromMark() {
        double latMin = 33.127305;
        double latMax = 39.214066;
        double lonMin = 45.063108;
        double lonMax = 48.044160;
        for (int i = 0; i < 1; i++) {
            double lat = latMin + (latMax - latMin) * new Random().nextDouble();
            double lon = lonMin + (lonMax - lonMin) * new Random().nextDouble();
            arrayMarkers.add(map.addMarker(new MarkerOptions().title("\u200e" + arrayStructs.get(i).userName)
                                                              .snippet("\u200e" + "تیم :  " + arrayStructs.get(i).userTeam)
                                                              .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                                                              .position(new LatLng(lat, lon))));
        }

        latMin = 30.146354;
        latMax = 37.221921;
        lonMin = 48.033291;
        lonMax = 60.591714;
        for (int i = 1; i < 6; i++) {
            double lat = latMin + (latMax - latMin) * new Random().nextDouble();
            double lon = lonMin + (lonMax - lonMin) * new Random().nextDouble();
            arrayMarkers.add(map.addMarker(new MarkerOptions().title("\u200e" + arrayStructs.get(i).userName)
                                                              .snippet("\u200e" + "تیم :  " + arrayStructs.get(i).userTeam)
                                                              .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                                                              .position(new LatLng(lat, lon))));
        }

        latMin = 25.148777;
        latMax = 30.198552;
        lonMin = 49.451821;
        lonMax = 61.316259;
        for (int i = 6; i < 10; i++) {
            double lat = latMin + (latMax - latMin) * new Random().nextDouble();
            double lon = lonMin + (lonMax - lonMin) * new Random().nextDouble();
            arrayMarkers.add(map.addMarker(new MarkerOptions().title("\u200e" + arrayStructs.get(i).userName)
                                                              .snippet("\u200e" + "تیم :  " + arrayStructs.get(i).userTeam)
                                                              .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                                                              .position(new LatLng(lat, lon))));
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
