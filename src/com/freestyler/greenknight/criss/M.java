package com.freestyler.greenknight.criss;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Connection.Method;
import org.jsoup.Connection.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TextView;


/**
 * @author Javad
 * Dec 30, 2016 5:36:41 PM
 */
public class M {

    public void dialogUser(final Activity activity, final String name) {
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
                                             .data("action", "finduser")
                                             .data("name", name)
                                             .execute();

                    Document doc = response.parse();

                    JSONObject json = new JSONObject(doc.body().text());
                    final StructValues struct = new StructValues();
                    struct.userName = (json.getString("name").equals("null")) ? "بدون اسم" : json.getString("name");
                    struct.userKill = (json.getString("kill").equals("null")) ? "0" : json.getString("kill");
                    struct.userHurt = (json.getString("hurt").equals("null")) ? "0" : json.getString("hurt");
                    struct.userMony = (json.getString("mony").equals("null")) ? "0" : json.getString("mony");
                    struct.userPlay = (json.getString("play").equals("null")) ? "0" : json.getString("play");
                    struct.userWin = (json.getString("win").equals("null")) ? "0" : json.getString("win");
                    struct.userLose = (json.getString("lose").equals("null")) ? "0" : json.getString("lose");
                    struct.userTeam = (json.getString("team").equals("null")) ? "" : json.getString("team");
                    struct.userImg = (json.getString("img").equals("null")) ? "" : json.getString("img");
                    struct.userDesc = (json.getString("desc").equals("null")) ? "" : json.getString("desc");
                    struct.userTime = (json.getString("time").equals("null")) ? "" : json.getString("time");
                    struct.userUUID = (json.getString("uuid").equals("null")) ? "" : json.getString("uuid");

                    G.HANDLER.post(new Runnable() {

                        Bitmap bitmap = null;


                        @Override
                        public void run() {
                            Glide.with(G.context).load(struct.userImg).asBitmap().into(new SimpleTarget<Bitmap>() {

                                @Override
                                public void onResourceReady(final Bitmap resource, GlideAnimation glideAnimation) {
                                    bitmap = resource;
                                    dialogUser(activity, struct, bitmap);
                                }


                                @Override
                                public void onLoadFailed(Exception e, Drawable errorDrawable) {
                                    super.onLoadFailed(e, errorDrawable);
                                    dialogUser(activity, struct, bitmap);
                                }
                            });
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


    public void dialogUser(final Activity activity, final StructValues item, Bitmap bitmap) {
        final Dialog dialog = new Dialog(activity);

        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setContentView(R.layout.dialog_user_data);
        dialog.setCancelable(true);

        LinearLayout layout = (LinearLayout) dialog.findViewById(R.id.lytDialogBk);
        G.setBackgroundDrawable(layout, G.getGradientDrawable("#EEEEEE", 12));
        layout.setPadding(8, 8, 8, 8);

        ImageView avatar = (ImageView) dialog.findViewById(R.id.imgDialogAvatar);
        TextView name = (TextView) dialog.findViewById(R.id.txtDialogName);
        TextView time = (TextView) dialog.findViewById(R.id.txtDialogTime);
        TextView kill = (TextView) dialog.findViewById(R.id.txtDialogKill);
        TextView hurt = (TextView) dialog.findViewById(R.id.txtDialogHurt);
        TextView money = (TextView) dialog.findViewById(R.id.txtDialogMoney);
        TextView play = (TextView) dialog.findViewById(R.id.txtDialogPlay);
        TextView win = (TextView) dialog.findViewById(R.id.txtDialogWin);
        TextView lose = (TextView) dialog.findViewById(R.id.txtDialogLose);
        TextView team = (TextView) dialog.findViewById(R.id.txtDialogTeam);
        TextView desc = (TextView) dialog.findViewById(R.id.txtDialogDesc);
        final EditText msg = (EditText) dialog.findViewById(R.id.edtDialogMsg);
        TextView submit = (TextView) dialog.findViewById(R.id.txtDialogMsgSubmit);
        TextView attack = (TextView) dialog.findViewById(R.id.txtDialogMsgAttack);

        if (activity.getLocalClassName().equals("ActivityWorld")) {
            attack.setVisibility(View.VISIBLE);
        }

        if (bitmap == null) {
            avatar.setImageResource(R.drawable.ic_launcher);
        } else {
            Glide.with(activity).load(item.userImg).into(avatar);
            Log.i("IMG", "" + item.userImg);
            //avatar.setImageBitmap(bitmap);
        }

        name.setText(item.userName);
        time.setText("عضویت در : " + item.userTime);
        kill.setText("کشتن : " + item.userKill);
        hurt.setText("صدمه : " + item.userHurt);
        money.setText("سکه : " + item.userMony);
        play.setText("بازی : " + item.userPlay);
        win.setText("پیروزی : " + item.userWin);
        lose.setText("شکست : " + item.userLose);
        team.setText("تیم : " + ((item.userTeam.equals("")) ? "ندارد" : item.userTeam));
        desc.setText(item.userDesc);

        //if (G.preferences.getBoolean("LEADER", false) && item.userTeam.equals("")) {
        if (PrefSecure.getBoolean("LEADER", false) && item.userTeam.equals("")) {
            team.setText(((item.userTeam.equals("")) ? "اضافه کردن به تیم" : "تیم : " + item.userTeam));
        }

        name.setTextColor(Color.parseColor("#4183D7"));
        kill.setTextColor(Color.parseColor("#CF000F"));
        hurt.setTextColor(Color.parseColor("#674172"));
        money.setTextColor(Color.parseColor("#F7CA18"));
        play.setTextColor(Color.parseColor("#D35400"));
        win.setTextColor(Color.parseColor("#1E824C"));
        lose.setTextColor(Color.parseColor("#446CB3"));
        team.setTextColor(Color.parseColor("#1E824C"));
        desc.setTextColor(Color.parseColor("#22313F"));
        time.setTextColor(Color.parseColor("#6C7A89"));
        G.setBackgroundDrawable(submit, G.getGradientDrawable("#446CB3", 12));
        G.setBackgroundDrawable(attack, G.getGradientDrawable("#CF000F", 12));

        submit.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                if (msg.getText().length() >= 4) {
                    if (canSend) {
                        canSend = false;
                        sendMsg(dialog, item.userUUID, msg.getText().toString());
                    }
                } else {
                    G.toast("متن پیام باید بیشتر باشد", false);
                }
            }
        });

        team.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                //if (G.preferences.getBoolean("LEADER", false) && item.userTeam.equals("")) {
                if (PrefSecure.getBoolean("LEADER", false) && item.userTeam.equals("")) {
                    addUser(item.userUUID);
                }
            }
        });

        attack.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                supportGame(activity);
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
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    Bitmap bitmap = null;


    @SuppressLint("InflateParams")
    public void dialogTeam(final Activity activity, final StructValues item) {
        final Dialog dialog = new Dialog(activity);

        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setContentView(R.layout.dialog_team_data);
        dialog.setCancelable(true);

        LinearLayout layout = (LinearLayout) dialog.findViewById(R.id.lytDialogBk);
        G.setBackgroundDrawable(layout, G.getGradientDrawable("#EEEEEE", 12));
        layout.setPadding(8, 8, 8, 8);

        TextView team = (TextView) dialog.findViewById(R.id.txtDialogTeam);
        TextView leader = (TextView) dialog.findViewById(R.id.txtDialogLeader);
        team.setText(item.teamName);
        leader.setText("لیدر : " + item.teamLeader);

        LinearLayout layouTitle = (LinearLayout) G.inflater.inflate(R.layout.dialog_team_user, null);
        ((ImageView) layouTitle.findViewById(R.id.imgAvatar)).setVisibility(View.INVISIBLE);
        ((TextView) layouTitle.findViewById(R.id.txtPlayer)).setText("     نام     ");
        ((TextView) layouTitle.findViewById(R.id.txtKill)).setText("     کشته     ");
        ((TextView) layouTitle.findViewById(R.id.txtHurt)).setText("     صدمه     ");
        ((TextView) layouTitle.findViewById(R.id.txtMoney)).setText("     سکه     ");
        ((TextView) layouTitle.findViewById(R.id.txtPlay)).setText("     بازی     ");
        ((TextView) layouTitle.findViewById(R.id.txtWin)).setText("    پیروزی    ");
        ((TextView) layouTitle.findViewById(R.id.txtLose)).setText("     شکست     ");
        layout.addView(layouTitle);

        final ArrayList<LinearLayout> lytUsers = new ArrayList<LinearLayout>();
        for (int i = 0; i < item.team_player.size(); i++) {
            lytUsers.add((LinearLayout) G.inflater.inflate(R.layout.dialog_team_user, null));

            Glide.with(activity).load(item.team_img.get(i)).into(((ImageView) lytUsers.get(i).findViewById(R.id.imgAvatar)));
            final int index = i;
            Glide.with(G.context).load(item.team_img.get(i)).asBitmap().into(new SimpleTarget<Bitmap>() {

                @Override
                public void onResourceReady(final Bitmap resource, GlideAnimation glideAnimation) {
                    bitmap = resource;
                    //((ImageView) lytUsers.get(index).findViewById(R.id.imgAvatar)).setImageBitmap(resource);
                }
            });

            ((TextView) lytUsers.get(i).findViewById(R.id.txtPlayer)).setText(item.team_player.get(i));
            ((TextView) lytUsers.get(i).findViewById(R.id.txtKill)).setText(item.team_kill.get(i));
            ((TextView) lytUsers.get(i).findViewById(R.id.txtHurt)).setText(item.team_hurt.get(i));
            ((TextView) lytUsers.get(i).findViewById(R.id.txtMoney)).setText(item.team_money.get(i));
            ((TextView) lytUsers.get(i).findViewById(R.id.txtPlay)).setText(item.team_play.get(i));
            ((TextView) lytUsers.get(i).findViewById(R.id.txtWin)).setText(item.team_win.get(i));
            ((TextView) lytUsers.get(i).findViewById(R.id.txtLose)).setText(item.team_lose.get(i));
            layout.addView(lytUsers.get(i));

            lytUsers.get(i).setOnClickListener(new OnClickListener() {

                @Override
                public void onClick(View v) {

                    final StructValues struct = new StructValues();
                    struct.userName = item.team_player.get(index);
                    struct.userKill = item.team_kill.get(index);
                    struct.userHurt = item.team_hurt.get(index);
                    struct.userMony = item.team_money.get(index);
                    struct.userPlay = item.team_play.get(index);
                    struct.userImg = item.team_img.get(index);
                    struct.userWin = item.team_win.get(index);
                    struct.userLose = item.team_lose.get(index);
                    struct.userTeam = item.teamName;
                    struct.userDesc = item.team_desc.get(index);
                    struct.userUUID = item.team_uuid.get(index);
                    //struct.userTime = json.getString("time");
                    struct.userTime = "";

                    dialogUser(activity, struct, bitmap);
                }
            });
        }

        layout.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        try {
            dialog.show();
        }
        catch (

        Exception e)

        {
            e.printStackTrace();
        }
    }

    private boolean canSend = true;


    private void sendMsg(final Dialog dialog, final String uuid, final String msg) {
        G.sendGoogleEvent("M", "sendMsg", "sendMsg()");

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
                                             .data("action", "msg")
                                             .data("uuid", uuid)
                                             .data("from", G.getUUID())
                                             .data("msg", msg)
                                             .execute();

                    Document doc = response.parse();

                    if (doc.body().text().equals("1")) {
                        G.toast("پیام ارسال شد", true);
                        G.HANDLER.post(new Runnable() {

                            @Override
                            public void run() {
                                dialog.dismiss();
                            }
                        });
                    } else if (doc.body().text().equals("0")) {
                        G.toast("پیام ارسال نشد", true);
                    } else if (doc.body().text().equals("2")) {
                        G.toast("ظرفیت پیامهای مخاطب پر میباشد", true);
                    } else if (doc.body().text().equals("3")) {
                        G.toast("نمیشه به خودت پیام بدی", true);
                    }
                    canSend = true;
                }
                catch (IOException e) {
                    canSend = true;
                    G.toast("ارتباط برقرار نشد", true);
                    e.printStackTrace();
                }
            }
        }).start();
    }


    private void addUser(final String id) {
        G.sendGoogleEvent("M", "addUser", "addUser()");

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
                                             .data("action", "add")
                                             .data("uuid", G.getUUID())
                                             .data("id", id)
                                             .execute();

                    Document doc = response.parse();

                    Log.i("ADD", doc.body().text());

                    if (doc.body().text().equals("1")) {
                        G.toast("درخواست ارسال شد", true);
                    } else if (doc.body().text().equals("0")) {
                        G.toast("درخواست انجام نمی شود", true);
                    } else if (doc.body().text().equals("2")) {
                        G.toast("بازیکن عضو تیمی دیگری شده", true);
                    } else if (doc.body().text().equals("3")) {
                        G.toast("تیم شما تکمیل می باشد ، جای عضو دیگری نیست !", true);
                    } else if (doc.body().text().equals("4")) {
                        G.toast("Limit Request", true);
                    }
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }


    public static void DialogSettings(View view) {
        int height = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48, G.context.getResources().getDisplayMetrics());
        view.setLayoutParams((new LayoutParams(LayoutParams.MATCH_PARENT, height)));
        ViewGroup.MarginLayoutParams viewParam = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        viewParam.setMargins(2, 2, 2, 2);

        ((TextView) view).setGravity(Gravity.CENTER);
        ((TextView) view).setTextColor(android.graphics.Color.parseColor("#FFFFFF"));
        ((TextView) view).setTypeface(Typeface.DEFAULT_BOLD);
        ((TextView) view).setTextSize(16);
    }


    private void supportGame(final Activity activity) {
        final Dialog dialog = new Dialog(activity);

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        G.setBackgroundDrawable(layout, G.getGradientDrawable("#EEEEEE", 12));
        layout.setPadding(8, 8, 8, 8);

        TextView txtCaption = new TextView(activity);
        txtCaption.setGravity(Gravity.CENTER);
        txtCaption.setTextColor(Color.parseColor("#22313F"));
        txtCaption.setTypeface(Typeface.DEFAULT_BOLD);
        txtCaption.setTextSize(18);
        txtCaption.setText("برای ساخت قسمت مبارزه آنلاین در بازی نیاز به کاربران بیشتری داریم \n"
                + "\n"
                + "لطفا برای ارسال بازی \n"
                + " \n"
                + "به سایر دوستان ، گروه ها و کانال ها از گزینه های زیر انتخاب کنید");
        layout.addView(txtCaption);

        TextView txtShareLink = new TextView(activity);
        G.setBackgroundDrawable(txtShareLink, G.getGradientDrawable("#446CB3", 12));
        txtShareLink.setText(" ارسال لینک بازی ");
        M.DialogSettings(txtShareLink);
        layout.addView(txtShareLink);

        TextView txtShareApp = new TextView(activity);
        G.setBackgroundDrawable(txtShareApp, G.getGradientDrawable("#1E824C", 12));
        txtShareApp.setText(" ارسال فایل بازی ");
        M.DialogSettings(txtShareApp);
        layout.addView(txtShareApp);

        txtShareApp.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                shareApp(activity);
            }
        });

        txtShareLink.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                G.sendGoogleEvent("M", "shareApp", "Link()");

                String appName = activity.getPackageManager().getApplicationLabel(G.pInfo.applicationInfo).toString();

                String shareBody = "نگاهی به تصاویر ، جزئیات بازی جدید 'شوالیه سبز' و دانلود \n"
                        + "https://goo.gl/xhBga0";
                Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
                sharingIntent.setType("text/plain");
                sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "«" + appName + "»");
                sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);
                activity.startActivity(Intent.createChooser(sharingIntent, appName + " رو به دیگران معرفی کن "));
            }
        });

        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setContentView(layout);
        dialog.setCancelable(true);

        try {
            dialog.show();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void shareApp(Activity activity) {
        G.sendGoogleEvent("M", "shareApp", "shareApp()");

        try {
            PackageManager pm = activity.getPackageManager();
            ApplicationInfo ai = pm.getApplicationInfo(activity.getPackageName(), 0);
            File srcFile = new File(ai.publicSourceDir);
            Intent share = new Intent();
            share.setAction(Intent.ACTION_SEND);
            share.setType("application/*");
            share.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(srcFile));
            activity.startActivity(Intent.createChooser(share, "ارسال «شوالیه سبز»"));
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

}
