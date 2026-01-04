package com.freestyler.greenknight.multiplayer;

import java.util.ArrayList;
import com.bumptech.glide.Glide;
import com.freestyler.greenknight.criss.G;
import com.freestyler.greenknight.criss.R;
import android.util.Base64;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;


public class AdapterListMap extends ArrayAdapter<StructValues> {

    public static MultiPlayerActivity activity;


    public AdapterListMap(MultiPlayerActivity pActivity, ArrayList<StructValues> array) {
        super(G.context, R.layout.adapter_newmap, array);
        activity = pActivity;
    }


    private static class ViewHolder {

        //Here join the XML VIEW <<
        public TextView     txtPosition;
        public ImageView    imgMain;
        public LinearLayout lytMain;


        public ViewHolder(View view) {
            txtPosition = (TextView) view.findViewById(R.id.txtMultiPlayerAdapterPosition);
            imgMain = (ImageView) view.findViewById(R.id.imgMultiPlayerAdapterMain);
            lytMain = (LinearLayout) view.findViewById(R.id.lytMultiPlayerAdapterContent);
        }


        public void fill(final ArrayAdapter<StructValues> adapter, final StructValues item, final int position) {
            txtPosition.setText("" + (position + 1));
            try {
                String base64 = Base64Image.getBase64(position + 1);
                final String pureBase64Encoded = base64.substring(base64.indexOf(",") + 1);
                final byte[] decodedBytes = Base64.decode(pureBase64Encoded, Base64.DEFAULT);
                Glide.with(G.context).load(decodedBytes).crossFade().fitCenter().into(imgMain);
            }
            catch (Exception e) {
                e.printStackTrace();
            }

            lytMain.setOnClickListener(new OnClickListener() {

                @Override
                public void onClick(View v) {
                    activity.level = position + 1;
                    activity.readGameLevelFile("" + (position + 1));
                    activity.randomHardPoint();
                }
            });
        }
    }

    private int lastPosition = -1;


    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        StructValues item = getItem(position);
        if (convertView == null) {
            convertView = G.inflater.inflate(R.layout.adapter_newmap, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        holder.fill(this, item, position);
        /*
        ObjectAnimator animation = (ObjectAnimator) AnimatorInflater.loadAnimator(getContext(), (position > lastPosition) ? R.anim.push_down_in : R.anim.push_up_in);
        animation.setTarget(convertView);
        animation.setDuration(500);
        animation.start();
        lastPosition = position;*/
        return convertView;
    }
}