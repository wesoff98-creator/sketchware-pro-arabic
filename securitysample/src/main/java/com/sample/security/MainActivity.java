package com.sample.security;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Exactly the Java that Sketchware Pro's nine security blocks generate, with the block
 * parameters replaced by literals. Compiling this proves the templates emit valid Java.
 */
public class MainActivity extends AppCompatActivity {

    private String _hash = "";
    private String _key = "";
    private String _enc = "";
    private String _dec = "";
    private String _cert = "";
    private boolean _ok = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        runGeneratedBlocks();
    }

    private void runGeneratedBlocks() {
        // securitySha256File
        try {
          java.security.MessageDigest _md = java.security.MessageDigest.getInstance("SHA-256");
          java.io.FileInputStream _in = new java.io.FileInputStream("/sdcard/a.pdf");
          byte[] _buf = new byte[8192];
          int _n;
          while ((_n = _in.read(_buf)) > 0) { _md.update(_buf, 0, _n); }
          _in.close();
          byte[] _d = _md.digest();
          StringBuilder _sb = new StringBuilder();
          for (byte _b : _d) { _sb.append(String.format("%02x", _b)); }
          _hash = _sb.toString();
        } catch (Exception _e) { }

        // securitySha256Text
        try {
          java.security.MessageDigest _md = java.security.MessageDigest.getInstance("SHA-256");
          byte[] _d = _md.digest("مرحبا".getBytes("UTF-8"));
          StringBuilder _sb = new StringBuilder();
          for (byte _b : _d) { _sb.append(String.format("%02x", _b)); }
          _hash = _sb.toString();
        } catch (Exception _e) { }

        // securityAesEncrypt
        try {
          byte[] _key = java.util.Base64.getDecoder().decode(_key);
          javax.crypto.spec.SecretKeySpec _ks = new javax.crypto.spec.SecretKeySpec(_key, "AES");
          javax.crypto.Cipher _c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
          byte[] _iv = new byte[12];
          new java.security.SecureRandom().nextBytes(_iv);
          _c.init(javax.crypto.Cipher.ENCRYPT_MODE, _ks, new javax.crypto.spec.GCMParameterSpec(128, _iv));
          byte[] _ct = _c.doFinal("نص سري".getBytes("UTF-8"));
          byte[] _out = new byte[_iv.length + _ct.length];
          System.arraycopy(_iv, 0, _out, 0, _iv.length);
          System.arraycopy(_ct, 0, _out, _iv.length, _ct.length);
          _enc = java.util.Base64.getEncoder().encodeToString(_out);
        } catch (Exception _e) { }

        // securityAesDecrypt
        try {
          byte[] _key = java.util.Base64.getDecoder().decode(_key);
          byte[] _all = java.util.Base64.getDecoder().decode(_enc);
          byte[] _iv = java.util.Arrays.copyOfRange(_all, 0, 12);
          byte[] _ct = java.util.Arrays.copyOfRange(_all, 12, _all.length);
          javax.crypto.spec.SecretKeySpec _ks = new javax.crypto.spec.SecretKeySpec(_key, "AES");
          javax.crypto.Cipher _c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
          _c.init(javax.crypto.Cipher.DECRYPT_MODE, _ks, new javax.crypto.spec.GCMParameterSpec(128, _iv));
          _dec = new String(_c.doFinal(_ct), "UTF-8");
        } catch (Exception _e) { }

        // securityKeystoreGenerateKey
        try {
          byte[] _raw = new byte[32];
          new java.security.SecureRandom().nextBytes(_raw);
          java.security.KeyStore _ks = java.security.KeyStore.getInstance("AndroidKeyStore");
          _ks.load(null);
          javax.crypto.spec.SecretKeySpec _spec = new javax.crypto.spec.SecretKeySpec(_raw, "AES");
          _ks.setEntry("app_key", new java.security.KeyStore.SecretKeyEntry(_spec), null);
          _key = java.util.Base64.getEncoder().encodeToString(_raw);
        } catch (Exception _e) { }

        // securityKeystoreReadKey
        try {
          java.security.KeyStore _ks = java.security.KeyStore.getInstance("AndroidKeyStore");
          _ks.load(null);
          javax.crypto.SecretKey _k = (javax.crypto.SecretKey) _ks.getKey("app_key", null);
          byte[] _enc = _k == null ? null : _k.getEncoded();
          _hash = _enc == null ? "" : java.util.Base64.getEncoder().encodeToString(_enc);
        } catch (Exception _e) { }

        // securityCheckTls
        new Thread(new Runnable() {
          public void run() {
            try {
              javax.net.ssl.HttpsURLConnection _c = (javax.net.ssl.HttpsURLConnection) new java.net.URL("https://example.com").openConnection();
              _c.setConnectTimeout(10000);
              _c.setReadTimeout(10000);
              _c.connect();
              java.security.cert.Certificate[] _certs = _c.getServerCertificates();
              _cert = _certs.length > 0 ? _certs[0].toString() : "";
              _c.disconnect();
            } catch (Exception _e) { _cert = ""; }
          }
        }).start();

        // securityVerifyFileHash
        try {
          java.security.MessageDigest _md = java.security.MessageDigest.getInstance("SHA-256");
          java.io.FileInputStream _in = new java.io.FileInputStream("/sdcard/a.pdf");
          byte[] _buf = new byte[8192];
          int _n;
          while ((_n = _in.read(_buf)) > 0) { _md.update(_buf, 0, _n); }
          _in.close();
          byte[] _d = _md.digest();
          StringBuilder _sb = new StringBuilder();
          for (byte _b : _d) { _sb.append(String.format("%02x", _b)); }
          _ok = _sb.toString().equalsIgnoreCase(_hash);
        } catch (Exception _e) { _ok = false; }

        // securitySecureRandom - a type "d" block is an expression, so the sample assigns it
        int _rnd = new java.security.SecureRandom().nextInt(1000000);
    }
}
