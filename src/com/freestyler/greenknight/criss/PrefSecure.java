package com.freestyler.greenknight.criss;

import java.io.UnsupportedEncodingException;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;


/**
 * @author Javad
 * Dec 29, 2016 4:57:03 PM
 */
public class PrefSecure {

    /*
         G.preferences.getInt("KILL", 0)
         G.preferences.getInt("HURT", 0)
         G.preferences.getInt("MONY", 0)
         G.preferences.getInt("PLAY", 0)
         G.preferences.getInt("WIN", 0)
         G.preferences.getInt("LOSE", 0)
         G.preferences.getInt("COIN", 0)
         G.preferences.getInt("STARS", 0)
         G.preferences.getInt("G_CINEMA", 0)
     */

    private void run(SharedPreferences.Editor editor, boolean status, String[] keys) {
        Log.d("BASE64", "CALL");
        if (status) { // Creat Keys -> To String
            for (String key: keys) {
                int value = getInt(key, (key).equals("COIN") ? G.COIN_DEFULT : 0);
                Log.i("BASE64", key + " " + value);
                editor.putInt(key, value);
                editor.commit();
            }
        } else { // New Secure Keys And Destroy Old Keys -> To Base64
            for (String key: keys) {
                int value = G.preferences.getInt(key, (key).equals("COIN") ? G.COIN_DEFULT : 0);
                put(editor, key, value);
                Log.e("BASE64", key + " " + value);
                editor.remove(key);
                editor.commit();
            }
        }
    }


    public static void put(SharedPreferences.Editor editor, String key, Object value) {
        editor.putString(encodeString(key), encodeString("" + value));
        editor.commit();
    }


    public static int getInt(String key, int defult) {
        try {
            String valueCode = G.preferences.getString(encodeString(key), "" + defult);

            if (valueCode.equals("" + defult)) {
                return defult;
            } else {
                return Integer.parseInt(decodeString(valueCode));
            }

        }
        catch (Exception e) {
            e.printStackTrace();
            return defult;
        }
    }


    public static float getFloat(String key, float defult) {
        try {
            String valueCode = G.preferences.getString(encodeString(key), "" + defult);

            if (valueCode.equals("" + defult)) {
                return defult;
            } else {
                return Float.parseFloat(decodeString(valueCode));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            return defult;
        }
    }


    public static String getString(String key, String defult) {
        try {
            String valueCode = G.preferences.getString(encodeString(key), "" + defult);

            if (valueCode.equals("" + defult)) {
                return defult;
            } else {
                return decodeString(valueCode);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            return defult;
        }
    }


    public static boolean getBoolean(String key, boolean defult) {
        try {
            String valueCode = G.preferences.getString(encodeString(key), "" + defult);

            if (valueCode.equals("" + defult)) {
                return defult;
            } else {
                return decodeString(valueCode).equals("true") ? true : false;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            return defult;
        }
    }


    public static void remove(SharedPreferences.Editor editor, String key) {
        editor.remove(encodeString(key));
    }


    private static String encodeString(String str) {
        try {
            byte[] data = new byte[0];
            data = str.getBytes("UTF-8");

            String base64Encoded = Base64.encodeToString(data, Base64.NO_WRAP);
            return base64Encoded;
        }
        catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return "";
        }
    }


    private static String decodeString(String encoded) {
        try {
            byte[] dataDec = Base64.decode(encoded, Base64.NO_WRAP);
            String decodedString = new String(dataDec, "UTF-8");
            return decodedString;
        }
        catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return "";
        }
    }

}
