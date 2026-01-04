package recycler;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UnsupportedEncodingException;
import org.json.JSONException;
import org.json.JSONObject;
import com.freestyler.greenknight.criss.G;
import android.util.Base64;
import android.util.Log;


/**
 * @author Javad
 * Dec 13, 2016 12:03:39 PM
 */
public class IO {

    private static void writeOutPut(String path, String data) {
        Log.i("WRITE_STREAM", "data : " + data);
        ObjectOutputStream outputStream = null;
        try {
            outputStream = new ObjectOutputStream(new FileOutputStream(path));
            outputStream.writeUTF(data);
        }
        catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                outputStream.flush();
                outputStream.close();
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    private static String readInput(String path) {
        File file = new File(path);
        if ( !file.exists()) {
            return "{}";
        } else {
            ObjectInputStream outputStream = null;
            String json = "{}";
            try {
                outputStream = new ObjectInputStream(new FileInputStream(path));
                json = outputStream.readUTF();
                Log.i("READ_STREAM", "from file : " + json);
            }
            catch (FileNotFoundException e) {
                e.printStackTrace();
            }
            catch (IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    outputStream.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
            return json;
        }
    }


    @SuppressWarnings("finally")
    private static String encodeString(String str) {
        byte[] data = new byte[0];

        try {
            data = str.getBytes("UTF-8");

        }
        catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } finally {
            String base64Encoded = Base64.encodeToString(data, Base64.DEFAULT);
            return base64Encoded;
        }
    }


    @SuppressWarnings("finally")
    private static String decodeString(String encoded) {
        byte[] dataDec = Base64.decode(encoded, Base64.DEFAULT);
        String decodedString = "";
        try {

            decodedString = new String(dataDec, "UTF-8");
        }
        catch (UnsupportedEncodingException e) {
            e.printStackTrace();

        } finally {
            return decodedString;
        }
    }


    public static void put(String key, String value) {
        try {
            JSONObject job = new JSONObject(IO.readInput(G.DATA_FILE));
            job.put(IO.encodeString(key), IO.encodeString(value));
            IO.writeOutPut(G.DATA_FILE, job.toString());
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
    }


    public static void put(String key, int value) {
        try {
            JSONObject job = new JSONObject(IO.readInput(G.DATA_FILE));
            job.put(IO.encodeString(key), IO.encodeString("" + value));
            IO.writeOutPut(G.DATA_FILE, job.toString());
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
    }


    public static void put(String key, float value) {
        try {
            JSONObject job = new JSONObject(IO.readInput(G.DATA_FILE));
            job.put(IO.encodeString(key), IO.encodeString("" + value));
            IO.writeOutPut(G.DATA_FILE, job.toString());
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
    }


    public static String get(String key) {
        try {
            JSONObject job = new JSONObject(IO.readInput(G.DATA_FILE));
            return IO.decodeString(job.getString(IO.encodeString(key)));
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
        return "";
    }


    public static int getInt(String key) {
        try {
            JSONObject job = new JSONObject(IO.readInput(G.DATA_FILE));
            return Integer.parseInt(IO.decodeString(job.getString(IO.encodeString(key))));
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
        catch (NumberFormatException e) {
            e.printStackTrace();
        }
        return 0;
    }


    public static float getFloat(String key) {
        try {
            JSONObject job = new JSONObject(IO.readInput(G.DATA_FILE));
            return Float.parseFloat(IO.decodeString(job.getString(IO.encodeString(key))));
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
        catch (NumberFormatException e) {
            e.printStackTrace();
        }
        return 0.0f;
    }

}
