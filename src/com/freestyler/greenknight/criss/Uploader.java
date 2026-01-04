package com.freestyler.greenknight.criss;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import org.jsoup.Connection.Method;
import org.jsoup.Connection.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Message;
import android.preference.PreferenceManager;
import android.util.Log;
import android.webkit.MimeTypeMap;


/**
 * @author Javad
 * Dec 15, 2016 6:15:51 PM
 */
class Uploader extends AsyncTask<Void, Integer, Void> implements DialogInterface.OnCancelListener {

    private static String               key;
    private static String               server;
    private String                      filePath;
    private String                      id;
    private String                      link;
    private static String               upLoadServerUri = null;
    private SharedPreferences           settings;
    private int                         list_count;

    private ProgressDialog              progressDialog;
    private String                      url;
    private File                        file;

    private static BaseActivitySettings activity;

    private static String               ss;
    private static int                  status;


    public static void upload(BaseActivitySettings pActivity, final File pFile) {
        activity = pActivity;

        final Handler handler = new Handler() {

            @Override
            public void handleMessage(Message msg) {

                if (status == 1 && (pFile != null)) {
                    new Uploader("http://picofile.com", new File(pFile.getAbsolutePath())).execute();
                } else {
                    // error
                    G.toast("error", true);
                }
            }

        };

        new Thread() {

            @Override
            public void run() {

                ss = null;
                status = 0;
                try {
                    URL url = null;
                    url = new URL("http://www.picofile.com/");
                    URLConnection conn = url.openConnection();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String line = "";
                    while ((line = reader.readLine()) != null) {
                        ss = ss + line;
                    }
                }
                catch (Exception e) {
                    //Log.e("ERR", e.getMessage());
                    G.toast("اختلال در ارتباط بعدا تلاش کنید", true);
                }

                if (ss != null) {

                    if (ss.indexOf("var guid = ") > 0) {
                        key = ss.substring(ss.indexOf("var guid = ") + 12);
                        key = key.substring(0, key.indexOf("\""));

                        server = ss.substring(ss.indexOf("var uploadServers = ") + 21);
                        server = server.substring(0, server.indexOf("\""));

                        if (server.indexOf(",") > 0) {

                            server = server.substring(0,
                                    server.indexOf(","));
                        }
                        upLoadServerUri = "http://" + server + ".picofile.com/file/upload/?uploadkey=" + key + "_1";
                        status = 1;
                    }
                }
                handler.sendEmptyMessage(0);
            }
        }.start();
    }


    public Uploader(String url, File file) {
        if (url != null && file != null) {
            filePath = file.getAbsoluteFile().toString();
            this.url = upLoadServerUri;
            this.file = new File(filePath);
        }
    }


    @Override
    protected void onPreExecute() {
        progressDialog = new ProgressDialog(activity);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.setTitle("در حال ارسال فايل ...");
        progressDialog.setMessage("لطفا چند لحظه صبر کنيد ...\nزمان  ارسال بستگي به حجم فایل و سرعت اينترنت شما دارد .");
        progressDialog.setCancelable(false);
        progressDialog.setMax((int) file.length());
        progressDialog.show();

        //prgrs.setMax((int) file.length());
    }


    @Override
    protected Void doInBackground(Void... v) {
        HttpURLConnection.setFollowRedirects(false);
        HttpURLConnection connection = null;
        String fileName = file.getName();
        String lineEnd = "\r\n";
        String boundary = "AaB03x87yxdkjnxvi7";

        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("POST");

            String tail = "";

            tail += lineEnd;
            tail += "------WebKitFormBoundary" + boundary + lineEnd;
            tail += "Content-Disposition: form-data; name=\"folderid\"" + lineEnd;
            tail += lineEnd;
            tail += "0" + lineEnd;

            tail += "------WebKitFormBoundary" + boundary + lineEnd;
            tail += "Content-Disposition: form-data; name=\"filename\"" + lineEnd;

            tail += lineEnd;
            tail += new File(fileName).getName() + lineEnd;

            tail += "------WebKitFormBoundary" + boundary + "--" + lineEnd;

            connection.setDoOutput(true);

            connection.setRequestProperty("Cache-Contro", "max-age=0");
            connection.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8");
            connection.setRequestProperty("Origin", "http://www.picofile.com");

            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/33.0.1707.0 Safari/537.36");

            connection.setRequestProperty("Origin", "http://www.picofile.com");
            connection.setRequestProperty("Accept-Encoding", "gzip,deflate,sdch");
            connection.setRequestProperty("Accept-Language", "en");

            connection.setRequestProperty("ENCTYPE", "multipart/form-data");
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=----WebKitFormBoundary" + boundary);

            String url1 = fileName;
            String extension = url1.substring(url1.lastIndexOf("."));
            String mimeTypeMap = MimeTypeMap.getFileExtensionFromUrl(extension);
            String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(mimeTypeMap);

            String metadataPart = "------WebKitFormBoundary" + boundary + lineEnd;

            metadataPart += "Content-Disposition: form-data; name=\"fileupload\"; filename=\"" + new File(fileName).getName() + "\"" + lineEnd;

            metadataPart += "Content-Type: " + mimeType + lineEnd;

            metadataPart += lineEnd;

            long fileLength = file.length() + tail.length();

            String stringData = metadataPart;

            long requestLength = stringData.length() + fileLength;
            connection.setRequestProperty("Content-length", "" + requestLength);
            connection.setFixedLengthStreamingMode((int) requestLength);
            connection.connect();

            DataOutputStream out = new DataOutputStream(connection.getOutputStream());
            out.writeBytes(stringData);
            out.flush();

            int progress = 0;
            int bytesRead = 0;
            byte buf[] = new byte[1024];
            BufferedInputStream bufInput = new BufferedInputStream(new FileInputStream(file));
            while ((bytesRead = bufInput.read(buf)) != -1) {
                // write output
                out.write(buf, 0, bytesRead);
                out.flush();
                progress += bytesRead;
                // update progress bar
                publishProgress(progress);
                //Log.i("PRG", "" + progress);
            }

            // Write closing boundary and close stream
            out.writeBytes(tail);
            out.flush();
            out.close();

            // Get server response
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()));
            String line = "";
            StringBuilder builder = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }

        }
        catch (Exception e) {
            // Exception
            G.toast("اختلال در ارتباط بعدا تلاش کنید", true);
        } finally {
            if (connection != null)
                connection.disconnect();
        }

        return null;
    }


    @Override
    protected void onProgressUpdate(Integer... progress) {
        progressDialog.setProgress((progress[0]));
        //prgrs.setProgress((int) (progress[0]));
    }


    @Override
    protected void onPostExecute(Void v) {
        progressDialog.dismiss();

        final ProgressDialog progDailog1 = ProgressDialog.show(activity, "", "درحال ثبت ...", true);
        final Handler handler = new Handler() {

            @Override
            public void handleMessage(Message msg) {

                // show result
                settings = PreferenceManager.getDefaultSharedPreferences(G.context);
                list_count = settings.getInt("list_count", 0);

                list_count++;

                SharedPreferences.Editor editor = settings.edit();

                editor.putInt("list_count", list_count);

                editor.commit();

                editor.putString("file_" + String.valueOf(list_count - 1).trim(), new File(filePath).getName());

                editor.putString("link_" + String.valueOf(list_count - 1).trim(), link);

                sendToServer(link);
            }
        };

        new Thread() {

            @Override
            public void run() {

                String ss = "";

                try {
                    URL url = null;
                    url = new URL(
                            "http://" + server + ".picofile.com/file/gettotalfilesize?uploadkey=" + key + "_1&0.7081587801221758");
                    URLConnection conn = url.openConnection();
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));
                    String line = "";
                    while ((line = reader.readLine()) != null) {
                        ss = ss + line;
                    }
                }
                catch (Exception e) {
                    Log.e("ERR", e.getMessage());
                    G.toast("اختلال در ارتباط بعدا تلاش کنید", true);
                }

                ss = "";

                try {
                    URL url = null;
                    url = new URL(
                            "http://" + server + ".picofile.com/file/getcurrentfilesize?uploadkey=" + key + "_1&0.7700077518820763");
                    URLConnection conn = url.openConnection();
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));
                    String line = "";
                    while ((line = reader.readLine()) != null) {
                        ss = ss + line;
                    }

                }
                catch (Exception e) {
                    Log.e("ERR", e.getMessage());
                    G.toast("اختلال در ارتباط بعدا تلاش کنید", true);
                }

                ss = "";

                try {
                    URL url = null;
                    url = new URL(
                            "http://" + server + ".picofile.com/file/fileuploadinfo?uploadkey=" + key + "_1&0.759657516842708");
                    URLConnection conn = url.openConnection();
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));
                    String line = "";
                    while ((line = reader.readLine()) != null) {
                        ss = ss + line;
                    }
                }
                catch (Exception e) {
                    Log.e("ERR", e.getMessage());
                    G.toast("اختلال در ارتباط بعدا تلاش کنید", true);
                }
                try {
                    id = ss.substring(ss.indexOf("\"fileId\":") + 9);
                    id = id.substring(0, id.indexOf(","));
                }
                catch (IndexOutOfBoundsException e) {
                    G.toast("اختلال در ارتباط ، بعدا تلاش کنید", true);
                }

                link = "http://" + server + ".picofile.com/file/" + id + "/" + new File(filePath).getName() + ".html";
                sendToServer(link);

                ss = "";

                try {
                    URL url = null;
                    url = new URL("http://" + server + ".picofile.com/file/ClearApps?uploadkey=" + key + "_1&0.8737242680508643");
                    URLConnection conn = url.openConnection();
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));
                    String line = "";
                    while ((line = reader.readLine()) != null) {
                        ss = ss + line;
                    }

                }
                catch (Exception e) {
                    Log.e("ERR", e.getMessage());
                    G.toast("اختلال در ارتباط بعدا تلاش کنید", true);
                }

                handler.sendEmptyMessage(0);
                progDailog1.dismiss();
            }
        }.start();

    }


    @Override
    public void onCancel(DialogInterface dialog) {
        cancel(true);
        dialog.dismiss();
    }


    private void sendToServer(final String img) {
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
                                             .data("action", "img")
                                             .data("uuid", G.getUUID())
                                             .data("img", img)
                                             .execute();

                    Document doc = response.parse();
                    if (doc.body().text().equals("1")) {
                        G.toast("ثبت شد", true);
                        Editor editor = G.preferences.edit();
                        editor.putString("IMG", filePath);
                        editor.commit();
                    } else if (doc.body().text().equals("0")) {
                        G.toast("خطا در ثبت تصویر", true);
                    }
                }
                catch (IOException e) {
                    G.toast("ارتباط برقرار نشد", false);
                }
            }
        }).start();
    }
}