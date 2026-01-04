package com.freestyler.greenknight.criss;

import java.util.ArrayList;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import android.animation.AnimatorInflater;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;


/**
 * @author Javad
 * Nov 9, 2016 2:35:12 PM
 */
public class AdapterTopList extends ArrayAdapter<StructValues> {

    private static int             list = 0;
    private static boolean         team = false;
    private static ActivityTopList activity;


    public AdapterTopList(ActivityTopList pActivity, ArrayList<StructValues> array, int pList, boolean pTeam) {
        super(G.context, (pTeam) ? R.layout.adapter_toplist_team : R.layout.adapter_toplist_user, array);
        activity = pActivity;
        team = pTeam;
        list = pList;
    }


    private static class ViewHolder {

        LinearLayout  content;
        ImageView     avatar;
        TextView      rank;
        TextView      name;
        TextView      value;

        TextView      kill;
        TextView      hurt;
        TextView      mony;
        TextView      play;
        TextView      win;
        TextView      lose;

        public Bitmap bitmap;


        public ViewHolder(View view) {
            content = (LinearLayout) view.findViewById(R.id.lytTopContent);
            avatar = (ImageView) view.findViewById(R.id.imgTopAvatar);
            rank = (TextView) view.findViewById(R.id.txtTopRank);
            name = (TextView) view.findViewById(R.id.txtTopName);
            value = (TextView) view.findViewById(R.id.txtTopValue);

            if ( !team) {
                switch (list) {
                    case 0:
                        value.setBackgroundColor(Color.parseColor("#CF000F"));
                        break;
                    case 1:
                        value.setBackgroundColor(Color.parseColor("#F7CA18"));
                        break;
                    case 2:
                        value.setBackgroundColor(Color.parseColor("#1F3A93"));
                        break;
                }
            } else {
                kill = (TextView) view.findViewById(R.id.txtTopKill);
                hurt = (TextView) view.findViewById(R.id.txtTopHurt);
                mony = (TextView) view.findViewById(R.id.txtTopMony);
                play = (TextView) view.findViewById(R.id.txtTopPlay);
                win = (TextView) view.findViewById(R.id.txtTopWin);
                lose = (TextView) view.findViewById(R.id.txtTopLose);
            }
            //    content.setBackgroundColor(Color.WHITE);
        }


        public void fill(final ArrayAdapter<StructValues> adapter, final StructValues item, final int position) {
            Log.e("ITEM", position + " ");

            rank.setText("" + (position + 1));

            if (team) {
                name.setText(item.teamName);

                kill.setText("کشتن : " + item.teamKill);
                hurt.setText("صدمه : " + item.teamHurt);
                mony.setText("سکه : " + item.teamMony);
                play.setText("بازی : " + item.teamPlay);
                win.setText("پیروزی : " + item.teamWin);
                lose.setText("شکست : " + item.teamLose);

            } else {
                name.setText(item.userName);

                if (item.userImg.equals("")) {
                    avatar.setImageResource(R.drawable.ic_launcher);
                    bitmap = null;
                } else {
                    Glide.with(G.context).load(activity.arrayStruct.get(position).userImg).asBitmap().into(new SimpleTarget<Bitmap>() {

                        @Override
                        public void onResourceReady(Bitmap resource, GlideAnimation glideAnimation) {
                            avatar.setImageBitmap(resource);
                            bitmap = resource;
                        }
                    });
                }

                switch (list) {
                    case 0:
                        value.setText("کشتن : " + item.userKill);
                        break;
                    case 1:
                        value.setText("سکه : " + item.userMony);
                        break;
                    case 2:
                        value.setText("بازی : " + item.userPlay);
                        break;
                }
            }

            content.setOnClickListener(new OnClickListener() {

                @Override
                public void onClick(View v) {
                    G.sendGoogleEvent("TopListAdapter", "content.OnClick", "Click : " + (team ? "team" : "user"));

                    if (team) {
                        new M().dialogTeam(activity, item);
                    } else {
                        new M().dialogUser(activity, item, bitmap);
                    }
                }
            });

        }

    }

    private int lastPosition = -1;


    @SuppressLint("NewApi")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        StructValues item = getItem(position);
        if (convertView == null) {
            convertView = G.inflater.inflate((team) ? R.layout.adapter_toplist_team : R.layout.adapter_toplist_user, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        holder.fill(this, item, position);

        if (Build.VERSION.SDK_INT >= 11) {
            ObjectAnimator animation = (ObjectAnimator) AnimatorInflater.loadAnimator(getContext(), (position > lastPosition) ? R.anim.push_down_in : R.anim.push_up_in);
            animation.setTarget(convertView);
            animation.setDuration(750);
            animation.start();
            lastPosition = position;
        }
        return convertView;
    }
}