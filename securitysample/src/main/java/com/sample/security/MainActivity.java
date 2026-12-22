package com.sample.security;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

/** The Java the nine security blocks generate, with literals in place of block parameters. */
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
          java.security.MessageDigest _secMd = java.security.MessageDigest.getInstance("SHA-256");
          java.io.FileInputStream _secIn = new java.io.FileInputStream("/sdcard/a.pdf");
          byte[] _secBuf = new byte[8192];
          int _secN;
          while ((_secN = _secIn.read(_secBuf)) > 0) { _secMd.update(_secBuf, 0, _secN); }
          _secIn.close();
          byte[] _secD = _secMd.digest();
          StringBuilder _secSb = new StringBuilder();
          for (byte _secB : _secD) { _secSb.append(String.format("%02x", _secB)); }
          _hash = _secSb.toString();
        } catch (Exception _e) { }

        // securitySha256Text
        try {
          java.security.MessageDigest _secMd = java.security.MessageDigest.getInstance("SHA-256");
          byte[] _secD = _secMd.digest("مرحبا".getBytes("UTF-8"));
          StringBuilder _secSb = new StringBuilder();
          for (byte _secB : _secD) { _secSb.append(String.format("%02x", _secB)); }
          _hash = _secSb.toString();
        } catch (Exception _e) { }

        // securityAesEncrypt
        try {
          byte[] _secKey = java.util.Base64.getDecoder().decode(_key);
          javax.crypto.spec.SecretKeySpec _secKs = new javax.crypto.spec.SecretKeySpec(_secKey, "AES");
          javax.crypto.Cipher _secC = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
          byte[] _secIv = new byte[12];
          new java.security.SecureRandom().nextBytes(_secIv);
          _secC.init(javax.crypto.Cipher.ENCRYPT_MODE, _secKs, new javax.crypto.spec.GCMParameterSpec(128, _secIv));
          byte[] _secCt = _secC.doFinal("نص سري".getBytes("UTF-8"));
          byte[] _secOut = new byte[_secIv.length + _secCt.length];
          System.arraycopy(_secIv, 0, _secOut, 0, _secIv.length);
          System.arraycopy(_secCt, 0, _secOut, _secIv.length, _secCt.length);
          _enc = java.util.Base64.getEncoder().encodeToString(_secOut);
        } catch (Exception _e) { }

        // securityAesDecrypt
        try {
          byte[] _secKey = java.util.Base64.getDecoder().decode(_key);
          byte[] _secAll = java.util.Base64.getDecoder().decode(_enc);
          byte[] _secIv = java.util.Arrays.copyOfRange(_secAll, 0, 12);
          byte[] _secCt = java.util.Arrays.copyOfRange(_secAll, 12, _secAll.length);
          javax.crypto.spec.SecretKeySpec _secKs = new javax.crypto.spec.SecretKeySpec(_secKey, "AES");
          javax.crypto.Cipher _secC = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
          _secC.init(javax.crypto.Cipher.DECRYPT_MODE, _secKs, new javax.crypto.spec.GCMParameterSpec(128, _secIv));
          _dec = new String(_secC.doFinal(_secCt), "UTF-8");
        } catch (Exception _e) { }

        // securityKeystoreGenerateKey
        try {
          byte[] _secRaw = new byte[32];
          new java.security.SecureRandom().nextBytes(_secRaw);
          java.security.KeyStore _secStore = java.security.KeyStore.getInstance("AndroidKeyStore");
          _secStore.load(null);
          javax.crypto.spec.SecretKeySpec _secSpec = new javax.crypto.spec.SecretKeySpec(_secRaw, "AES");
          _secStore.setEntry("app_key", new java.security.KeyStore.SecretKeyEntry(_secSpec), null);
          _key = java.util.Base64.getEncoder().encodeToString(_secRaw);
        } catch (Exception _e) { }

        // securityKeystoreReadKey
        try {
          java.security.KeyStore _secStore = java.security.KeyStore.getInstance("AndroidKeyStore");
          _secStore.load(null);
          javax.crypto.SecretKey _secK = (javax.crypto.SecretKey) _secStore.getKey("app_key", null);
          byte[] _secEnc = _secK == null ? null : _secK.getEncoded();
          _hash = _secEnc == null ? "" : java.util.Base64.getEncoder().encodeToString(_secEnc);
        } catch (Exception _e) { }

        // securityCheckTls
        new Thread(new Runnable() {
          public void run() {
            try {
              javax.net.ssl.HttpsURLConnection _secConn = (javax.net.ssl.HttpsURLConnection) new java.net.URL("https://example.com").openConnection();
              _secConn.setConnectTimeout(10000);
              _secConn.setReadTimeout(10000);
              _secConn.connect();
              java.security.cert.Certificate[] _secCerts = _secConn.getServerCertificates();
              _cert = _secCerts.length > 0 ? _secCerts[0].toString() : "";
              _secConn.disconnect();
            } catch (Exception _e) { _cert = ""; }
          }
        }).start();

        // securityVerifyFileHash
        try {
          java.security.MessageDigest _secMd = java.security.MessageDigest.getInstance("SHA-256");
          java.io.FileInputStream _secIn = new java.io.FileInputStream("/sdcard/a.pdf");
          byte[] _secBuf = new byte[8192];
          int _secN;
          while ((_secN = _secIn.read(_secBuf)) > 0) { _secMd.update(_secBuf, 0, _secN); }
          _secIn.close();
          byte[] _secD = _secMd.digest();
          StringBuilder _secSb = new StringBuilder();
          for (byte _secB : _secD) { _secSb.append(String.format("%02x", _secB)); }
          _ok = _secSb.toString().equalsIgnoreCase(_hash);
        } catch (Exception _e) { _ok = false; }

        // securitySecureRandom - a type "d" block is an expression, so the sample assigns it
        int _rnd = new java.security.SecureRandom().nextInt(1000000);
    }
}
