package com.freestyler.greenknight.criss;

/**
 * @author Javad
 * Dec 6, 2016 2:43:51 PM
 */
public class ReduceItems {

    public static void reduce(BaseActivityGame activity) {
        //if (G.preferences.getFloat("G_SPELLS", G.DEFULT_SPELLS) > 0 && G.preferences.getInt("PLAY", 0) % 2 == 0) {
        //activity.editor.putFloat("G_SPELLS", G.preferences.getFloat("G_SPELLS", G.DEFULT_SPELLS) - 1);
        //activity.editor.commit();
        if (PrefSecure.getFloat("G_SPELLS", G.DEFULT_SPELLS) > 0 && PrefSecure.getInt("PLAY", 0) % 2 == 0) {
            PrefSecure.put(activity.editor, "G_SPELLS", PrefSecure.getFloat("G_SPELLS", G.DEFULT_SPELLS) - 1);
        }

        //if (G.preferences.getInt("PLAY", 0) % 4 == 0) {
        if (PrefSecure.getInt("PLAY", 0) % 4 == 0) {
            reduceHelper(activity, "G_SPELL1");
            reduceHelper(activity, "G_SPELL2");
            reduceHelper(activity, "G_SPELL3");
            reduceHelper(activity, "G_SPEED");
            reduceHelper(activity, "G_GUN");
            reduceHelper(activity, "G_RELIFE");
            reduceHelper(activity, "G_GRAB");
            reduceHelper(activity, "G_CINEMA");

            //if (G.preferences.getInt("G_LEVEL", G.DEFULT_LEVEL) > 0) {
            //activity.editor.putInt("G_LEVEL", G.preferences.getInt("G_LEVEL", G.DEFULT_LEVEL) - 8);
            //activity.editor.commit();
            if (PrefSecure.getInt("G_LEVEL", G.DEFULT_LEVEL) > 0) {
                PrefSecure.put(activity.editor, "G_LEVEL", PrefSecure.getInt("G_LEVEL", G.DEFULT_LEVEL) - 8);
            }
        }
    }


    private static void reduceHelper(BaseActivityGame activity, String key) {
        //if (G.preferences.getFloat(key, 0) > 0) {
        //    activity.editor.putFloat(key, G.preferences.getFloat(key, 0) - 1);
        //    activity.editor.commit();
        //}
        if (PrefSecure.getFloat(key, 0) > 0) {
            PrefSecure.put(activity.editor, key, PrefSecure.getFloat(key, 0) - 1);
        }
    }
}
