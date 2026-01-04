package com.freestyler.greenknight.criss;

import java.io.IOException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import android.content.SharedPreferences;


/**
 * @author Javad
 * June 19, 2016 1:49:09 AM
 */
public class CurrentTimeMillis {

    private long                     time   = 0;

    private long                     start;
    private long                     elapsed;

    private String                   myurl  = G.server + "currentmilitime" + G.php + "?action";

    private SharedPreferences.Editor editor = G.preferences.edit();


    /**
     * <pre>
     * at the begin need get CurrentTimeMillis from server
     * this method need listener
     * this listener tell us is user limited and how much must be limit
     * </pre>
     */

    public void runTimeElapsLimit(final CurrentTimeMillis.DataRecived listener) {
        CurrentTimeMillis.DataRecived myListener = new DataRecived() {

            @Override
            public void onDataRecive(long data) {
                listener.onDataRecive(data);
            }
        };
        getCurrentTimeMillisFromServer(myurl, myListener);
    }


    public void setLimited(final String key, final long delay) {
        CurrentTimeMillis.DataRecived myListener = new DataRecived() {

            @Override
            public void onDataRecive(long data) {
                data += delay;
                editor.putLong(key, data);
                editor.commit();
            }
        };
        getCurrentTimeMillisFromServer(myurl, myListener);
    }


    /**
     * <b> >> this method must use in Listener (CurrentTimeMillis.DataRecived) , That Are in Your Activity</b>
     * <br>
     * <br>
     * @param key
     * to select last currentTimeMillis from preferences
     * @return 0 { no Limit for user } else { return currentTimeMillis user limit }
     */
    public long getElapsed(String key, long currentTimeMillis) {
        /**
         * if no preferences must set preferences currentTimeMillis + 0.5 min
         * if preferences was 0 means no time limit for that preferences
         */
        start = G.preferences.getLong(key, (currentTimeMillis + (5 * 60 * 1000)));
        if ( !G.preferences.contains(key)) { // not preferences set before, need new one
            editor.putLong(key, (currentTimeMillis + (5 * 60 * 1000)));
            editor.commit();
        }
        if (start == 0) { // no Limit
            return 0; //<!
        }
        /**
         * if elapsed was less than 0 elapsed end
         * and preferences must put 0 means limited end
         */
        elapsed = start - currentTimeMillis;
        if (elapsed <= 0) {
            editor.putLong(key, 0);
            editor.commit();
            return 0; //<!
        }
        /**
         * elapsed more than 0 and user must limit until time end
         */

        /**
         * int mm = (int) (elapsed / 60000);
         * int ss = ((int) (elapsed % 60000)) / 1000;
         * 
         * //Log.i("LOG", "mm : " + mm + " ss : " + ss); // some bug is in there ! not so big And no Important !!
         * String time = mm + ":" + ss;
         * if (mm < 10) {
         * time = "0" + mm + ":" + ss;
         * }
         * if (ss < 10) {
         * time = mm + ":" + "0" + ss;
         * }
         **/

        return elapsed;
    }


    /**
     * <pre>
     * PHP File :
     * 
     * &lt?
     * echo (microtime(true));
     * ?&gt
     * </pre>
     */
    private void getCurrentTimeMillisFromServer(final String url, final CurrentTimeMillis.DataRecived listener) {
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Document doc = Jsoup.connect(url).get();

                    time = Long.parseLong(doc.body().text());
                    // time = doc.body().text().length() < 12 ? (time * 100) : (time * 10); //!
                    listener.onDataRecive(time);

                }
                catch (IOException e) {
                    time = System.currentTimeMillis(); //bug : user can use device clock !
                    listener.onDataRecive(time);
                    e.printStackTrace();
                }
                catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }


    public interface DataRecived {

        public void onDataRecive(long data);

    }
}
