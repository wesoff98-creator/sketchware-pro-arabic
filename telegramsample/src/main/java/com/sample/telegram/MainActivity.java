package com.sample.telegram;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Holds exactly the Java that Sketchware Pro's five Telegram blocks generate, with the block
 * parameters replaced by literals. If this module compiles, the block templates produce valid
 * Java; nothing here talks to Telegram at build time.
 */
public class MainActivity extends AppCompatActivity {

    private String _tgText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        runGeneratedBlocks();
    }

    private void runGeneratedBlocks() {
        // telegramSendMessage
        new Thread(new Runnable() {
          public void run() {
            try {
              String _tg = "https://api.telegram.org/bot" + "123:ABC" + "/sendMessage?chat_id=" + "12345" + "&text=" + java.net.URLEncoder.encode("مرحبا من التطبيق", "UTF-8");
              java.net.HttpURLConnection _c = (java.net.HttpURLConnection) new java.net.URL(_tg).openConnection();
              _c.getInputStream().close();
              _c.disconnect();
            } catch (Exception _e) { }
          }
        }).start();

        // telegramSendInlineButtons
        new Thread(new Runnable() {
          public void run() {
            try {
              String _tg = "https://api.telegram.org/bot" + "123:ABC" + "/sendMessage?chat_id=" + "12345" + "&text=" + java.net.URLEncoder.encode("اختار", "UTF-8") + "&reply_markup=" + java.net.URLEncoder.encode("{\"inline_keyboard\":[[{\"text\":\"نعم\",\"callback_data\":\"yes\"}]]}", "UTF-8");
              java.net.HttpURLConnection _c = (java.net.HttpURLConnection) new java.net.URL(_tg).openConnection();
              _c.getInputStream().close();
              _c.disconnect();
            } catch (Exception _e) { }
          }
        }).start();

        // telegramSendPhoto
        new Thread(new Runnable() {
          public void run() {
            try {
              java.io.File _f = new java.io.File("/sdcard/DCIM/a.jpg");
              String _b = "----tg" + System.currentTimeMillis();
              java.net.HttpURLConnection _c = (java.net.HttpURLConnection) new java.net.URL("https://api.telegram.org/bot" + "123:ABC" + "/sendPhoto").openConnection();
              _c.setDoOutput(true);
              _c.setRequestMethod("POST");
              _c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + _b);
              java.io.OutputStream _o = _c.getOutputStream();
              java.io.PrintWriter _w = new java.io.PrintWriter(new java.io.OutputStreamWriter(_o, "UTF-8"), true);
              _w.append("--" + _b + "\r\n").append("Content-Disposition: form-data; name=\"chat_id\"\r\n\r\n").append("12345").append("\r\n");
              _w.append("--" + _b + "\r\n").append("Content-Disposition: form-data; name=\"caption\"\r\n\r\n").append("صورة").append("\r\n");
              _w.append("--" + _b + "\r\n").append("Content-Disposition: form-data; name=\"document\"; filename=\"" + _f.getName() + "\"\r\n").append("Content-Type: application/octet-stream\r\n\r\n").flush();
              java.io.FileInputStream _in = new java.io.FileInputStream(_f);
              byte[] _buf = new byte[4096];
              int _n;
              while ((_n = _in.read(_buf)) > 0) { _o.write(_buf, 0, _n); }
              _in.close();
              _o.flush();
              _w.append("\r\n--" + _b + "--\r\n").flush();
              _c.getInputStream().close();
              _c.disconnect();
            } catch (Exception _e) { }
          }
        }).start();

        // telegramSendFile
        new Thread(new Runnable() {
          public void run() {
            try {
              java.io.File _f = new java.io.File("/sdcard/a.pdf");
              String _b = "----tg" + System.currentTimeMillis();
              java.net.HttpURLConnection _c = (java.net.HttpURLConnection) new java.net.URL("https://api.telegram.org/bot" + "123:ABC" + "/sendDocument").openConnection();
              _c.setDoOutput(true);
              _c.setRequestMethod("POST");
              _c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + _b);
              java.io.OutputStream _o = _c.getOutputStream();
              java.io.PrintWriter _w = new java.io.PrintWriter(new java.io.OutputStreamWriter(_o, "UTF-8"), true);
              _w.append("--" + _b + "\r\n").append("Content-Disposition: form-data; name=\"chat_id\"\r\n\r\n").append("12345").append("\r\n");
              _w.append("--" + _b + "\r\n").append("Content-Disposition: form-data; name=\"caption\"\r\n\r\n").append("ملف").append("\r\n");
              _w.append("--" + _b + "\r\n").append("Content-Disposition: form-data; name=\"document\"; filename=\"" + _f.getName() + "\"\r\n").append("Content-Type: application/octet-stream\r\n\r\n").flush();
              java.io.FileInputStream _in = new java.io.FileInputStream(_f);
              byte[] _buf = new byte[4096];
              int _n;
              while ((_n = _in.read(_buf)) > 0) { _o.write(_buf, 0, _n); }
              _in.close();
              _o.flush();
              _w.append("\r\n--" + _b + "--\r\n").flush();
              _c.getInputStream().close();
              _c.disconnect();
            } catch (Exception _e) { }
          }
        }).start();

        // telegramGetLastMessage
        new Thread(new Runnable() {
          public void run() {
            try {
              java.net.HttpURLConnection _c = (java.net.HttpURLConnection) new java.net.URL("https://api.telegram.org/bot" + "123:ABC" + "/getUpdates?limit=1&offset=-1").openConnection();
              java.io.BufferedReader _r = new java.io.BufferedReader(new java.io.InputStreamReader(_c.getInputStream(), "UTF-8"));
              StringBuilder _sb = new StringBuilder();
              String _l;
              while ((_l = _r.readLine()) != null) { _sb.append(_l); }
              _r.close();
              _c.disconnect();
              org.json.JSONObject _j = new org.json.JSONObject(_sb.toString());
              _tgText = _j.getJSONArray("result").getJSONObject(0).getJSONObject("message").getString("text");
            } catch (Exception _e) { }
          }
        }).start();
    }
}
