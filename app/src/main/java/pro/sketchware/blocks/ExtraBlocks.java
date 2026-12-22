package pro.sketchware.blocks;

import android.util.Pair;

import com.besome.sketch.editor.LogicEditorActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import a.a.a.eC;
import a.a.a.jC;
import mod.hilal.saif.activities.tools.ConfigActivity;

public class ExtraBlocks {

    private final String eventName;
    private final String javaName;
    private final LogicEditorActivity logicEditor;
    private final eC projectDataManager;

    public ExtraBlocks(LogicEditorActivity logicEditor) {
        eventName = logicEditor.eventName;
        this.logicEditor = logicEditor;
        javaName = logicEditor.M.getJavaName();
        projectDataManager = jC.a(logicEditor.scId);
    }

    public static void extraBlocks(ArrayList<HashMap<String, Object>> arrayList) {
        arrayList.add(addBlock("caseStrAnd", " ", "", "case %s:", "#e1a92a", "حالة %s و"));
        arrayList.add(addBlock("caseNumAnd", " ", "", "case ((int)%s):", "#e1a92a", "حالة %d و"));
        arrayList.add(addBlock("كمّل التكرار", "f", "", "continue;", "#e1a92a", "كمّل التكرار"));
        arrayList.add(addBlock("isEmpty", "b", "", "%s.isEmpty()", "#e1a92a", "%s فاضي؟"));
        arrayList.add(addBlock("fileutilcopydir", " ", "", "FileUtil.copyDir(%1$s, %2$s);", "#a1887f", "انسخ مجلد من المسار %s إلى المسار %s"));
        arrayList.add(addBlock("instanceOfOperator", "b", "", "%1$s instanceof %2$s", "#e1a92a", "%s من نوع %s"));
        arrayList.add(addBlock("checkViewVisibility", "b", "", "%s.getVisibility() == View.%s", "#4a6cd4", "ظهور %m.view يساوي %m.visible"));
        arrayList.add(addBlock("intentHasExtra", "b", "", "getIntent().hasExtra(%s)", "#2ca5e2", "الشاشة عندها بيانات إضافية بمفتاح %s"));
        arrayList.add(addBlock("intentSetType", " ", "", "%s.setType(%s);", "#2ca5e2", "%m.intent اضبط النوع %s"));
        arrayList.add(addBlock("intentRemoveExtra", " ", "", "%s.removeExtra(%s);", "#2ca5e2", "%m.intent احذف بيانات بمفتاح %s"));
        arrayList.add(addBlock("fileContainsData", "b", "", "%1$s.contains(%2$s)", "#2ca5e2", "%m.file يحتوي %s"));
        arrayList.add(addBlock("viewGetChildAt", "v", "View", "%1$s.getChildAt(%2$s)", "#4a6cd4", "%m.view العنصر رقم %d"));
        arrayList.add(addBlock("strParseInteger", "d", "", "Integer.parseInt(%s)", "#5cb722", "حوّل إلى رقم صحيح %s"));
        arrayList.add(addBlock("stringSubSingle", "s", "", "%1$s.substring(%2$s)", "#5cb722", "%s جزء من النص %d"));
        arrayList.add(addBlock("webviewGetProgress", "d", "", "%1$s.getProgress()", "#4a6cd4", "%m.webview نسبة التحميل"));
        arrayList.add(addBlock("menuItemSetVisible", " ", "", "%1$s.setVisible(%2$s);", "#4a6cd4", "%m.MenuItem اضبط الظهور %b"));
        arrayList.add(addBlock("menuItemSetEnabled", " ", "", "%1$s.setEnabled(%2$s);", "#4a6cd4", "%m.MenuItem اضبط التفعيل %b"));
        arrayList.add(addBlock("menuFindItem", "v", "MenuItem", "menu.findItem(%s)", "#4a6cd4", "MenuItem ابحث عن عنصر %s.inputOnly"));
        arrayList.add(addBlock("listAddAll", " ", "", "%1$s.addAll(%2$s);", "#cc5b22", "%m.listStr ضيف كل عناصر %m.list"));
        // File Blocks
        arrayList.add(addBlock("fileCanExecute", "b", "", "%s.canExecute()", "#a1887f", "%m.File يقدر يتنفّذ"));
        arrayList.add(addBlock("fileCanRead", "b", "", "%s.canRead()", "#a1887f", "%m.File يقدر يتقرأ"));
        arrayList.add(addBlock("fileCanWrite", "b", "", "%s.canWrite()", "#a1887f", "%m.File يقدر يتكتب"));
        arrayList.add(addBlock("fileGetName", "s", "", "%s.getName()", "#a1887f", "%m.File الاسم"));
        arrayList.add(addBlock("fileGetParent", "s", "", "%s.getParent()", "#a1887f", "%m.File المجلد الأب"));
        arrayList.add(addBlock("fileGetPath", "s", "", "%s.getPath()", "#a1887f", "%m.File المسار"));
        arrayList.add(addBlock("fileIsHidden", "b", "", "%s.isHidden()", "#a1887f", "%m.File مخفي؟"));
        // Basically Command Block
        arrayList.add(addBlock("addPermission", " ", "", "", "#493F5A", "بلوك أوامر الأذونات: ضيف %m.Permission"));
        arrayList.add(addBlock("removePermission", " ", "", "", "#493F5A", "بلوك أوامر الأذونات: اشيل %m.Permission"));
        arrayList.add(addBlock("addCustomVariable", " ", "", "", "#493F5A", "بلوك متغير مخصص: ضيف متغير %s"));
        arrayList.add(addBlock("addInitializer", " ", "", "", "#493F5A", "بلوك التهيئة: ضيف تهيئة %s"));
        //OtpView Blocks
        arrayList.add(addBlock("otpViewSetFieldCount", " ", "", "%1$s.setFieldCount(%2$s);", "#4a6cd4", "%m.otpview اضبط عدد الخانات %d"));
        arrayList.add(addBlock("otpViewSetOTPText", " ", "", "%1$s.setOTPText(%2$s);", "#4a6cd4", "%m.otpview اضبط كود التحقق %s"));
        arrayList.add(addBlock("otpViewGetOTPText", "s", "", "%1$s.getOTPText()", "#4a6cd4", "%m.otpview كود التحقق"));
        arrayList.add(addBlock("otpViewSetOTPListener", "c", "", "%1$s.setOTPListener(new OTPListener() {\r\npublic void onOTPEntered(String _otp) {\r\n%2$s\r\n}\r\n});", "#4a6cd4", "%m.otpview عند إدخال كود التحقق -> _otp"));
        //SignInButton Blocks
        arrayList.add(addBlock("signInButtonSetColorScheme", " ", "", "%1$s.setColorScheme(SignInButton.%2$s);", "#4a6cd4", "%m.signinbutton اضبط الألوان %m.SignButtonColor"));
        arrayList.add(addBlock("signInButtonSetSize", " ", "", "%1$s.setSize(SignInButton.%2$s);", "#4a6cd4", "%m.signinbutton اضبط الحجم %m.SignButtonSize"));
        //Admob's AdView Blocks
        arrayList.add(addBlock("bannerAdViewLoadAd", " ", "", "{\r\nAdRequest adRequest = new AdRequest.Builder().build();\r\n%1$s.loadAd(adRequest);\r\n}", "#4a6cd4", "%m.adview حمّل الإعلان"));
        //RewardedVideoAd
        arrayList.add(addBlock("rewardedVideoAdLoad", " ", "", "RewardedAd.load(%2$s.this, _reward_ad_unit_id, new AdRequest.Builder().build(), _%1$s_rewarded_ad_load_callback);", "#2ca5e2", "%m.videoad حمّل في %m.activity"));
        arrayList.add(addBlock("rewardedVideoAdShow", " ", "", "%1s.show(%2$s.this, _%1$s_on_user_earned_reward_listener);", "#2ca5e2", "%m.videoad اعرض في %m.activity"));

        // --- Telegram: Bot API, no extra dependency. Every request runs off the main thread.
        arrayList.add(addBlock("telegramSendMessage", " ", "", "new Thread(new Runnable() {\n  public void run() {\n    try {\n      String _tg = \"https://api.telegram.org/bot\" + %1$s + \"/sendMessage?chat_id=\" + %2$s + \"&text=\" + java.net.URLEncoder.encode(%3$s, \"UTF-8\");\n      java.net.HttpURLConnection _c = (java.net.HttpURLConnection) new java.net.URL(_tg).openConnection();\n      _c.getInputStream().close();\n      _c.disconnect();\n    } catch (Exception _e) { }\n  }\n}).start();", "#2ca5e2", "تيليجرام: ابعت رسالة للبوت %s للشات %s نصها %s"));
        arrayList.add(addBlock("telegramSendInlineButtons", " ", "", "new Thread(new Runnable() {\n  public void run() {\n    try {\n      String _tg = \"https://api.telegram.org/bot\" + %1$s + \"/sendMessage?chat_id=\" + %2$s + \"&text=\" + java.net.URLEncoder.encode(%3$s, \"UTF-8\") + \"&reply_markup=\" + java.net.URLEncoder.encode(%4$s, \"UTF-8\");\n      java.net.HttpURLConnection _c = (java.net.HttpURLConnection) new java.net.URL(_tg).openConnection();\n      _c.getInputStream().close();\n      _c.disconnect();\n    } catch (Exception _e) { }\n  }\n}).start();", "#2ca5e2", "تيليجرام: ابعت رسالة بأزرار للبوت %s للشات %s نصها %s الأزرار %s"));
        arrayList.add(addBlock("telegramSendPhoto", " ", "", "new Thread(new Runnable() {\n  public void run() {\n    try {\n      java.io.File _f = new java.io.File(%3$s);\n      String _b = \"----tg\" + System.currentTimeMillis();\n      java.net.HttpURLConnection _c = (java.net.HttpURLConnection) new java.net.URL(\"https://api.telegram.org/bot\" + %1$s + \"/sendPhoto\").openConnection();\n      _c.setDoOutput(true);\n      _c.setRequestMethod(\"POST\");\n      _c.setRequestProperty(\"Content-Type\", \"multipart/form-data; boundary=\" + _b);\n      java.io.OutputStream _o = _c.getOutputStream();\n      java.io.PrintWriter _w = new java.io.PrintWriter(new java.io.OutputStreamWriter(_o, \"UTF-8\"), true);\n      _w.append(\"--\" + _b + \"\\r\\n\").append(\"Content-Disposition: form-data; name=\\\"chat_id\\\"\\r\\n\\r\\n\").append(%2$s).append(\"\\r\\n\");\n      _w.append(\"--\" + _b + \"\\r\\n\").append(\"Content-Disposition: form-data; name=\\\"caption\\\"\\r\\n\\r\\n\").append(%4$s).append(\"\\r\\n\");\n      _w.append(\"--\" + _b + \"\\r\\n\").append(\"Content-Disposition: form-data; name=\\\"document\\\"; filename=\\\"\" + _f.getName() + \"\\\"\\r\\n\").append(\"Content-Type: application/octet-stream\\r\\n\\r\\n\").flush();\n      java.io.FileInputStream _in = new java.io.FileInputStream(_f);\n      byte[] _buf = new byte[4096];\n      int _n;\n      while ((_n = _in.read(_buf)) > 0) { _o.write(_buf, 0, _n); }\n      _in.close();\n      _o.flush();\n      _w.append(\"\\r\\n--\" + _b + \"--\\r\\n\").flush();\n      _c.getInputStream().close();\n      _c.disconnect();\n    } catch (Exception _e) { }\n  }\n}).start();", "#2ca5e2", "تيليجرام: ابعت صورة للبوت %s للشات %s من المسار %s والتعليق %s"));
        arrayList.add(addBlock("telegramSendFile", " ", "", "new Thread(new Runnable() {\n  public void run() {\n    try {\n      java.io.File _f = new java.io.File(%3$s);\n      String _b = \"----tg\" + System.currentTimeMillis();\n      java.net.HttpURLConnection _c = (java.net.HttpURLConnection) new java.net.URL(\"https://api.telegram.org/bot\" + %1$s + \"/sendDocument\").openConnection();\n      _c.setDoOutput(true);\n      _c.setRequestMethod(\"POST\");\n      _c.setRequestProperty(\"Content-Type\", \"multipart/form-data; boundary=\" + _b);\n      java.io.OutputStream _o = _c.getOutputStream();\n      java.io.PrintWriter _w = new java.io.PrintWriter(new java.io.OutputStreamWriter(_o, \"UTF-8\"), true);\n      _w.append(\"--\" + _b + \"\\r\\n\").append(\"Content-Disposition: form-data; name=\\\"chat_id\\\"\\r\\n\\r\\n\").append(%2$s).append(\"\\r\\n\");\n      _w.append(\"--\" + _b + \"\\r\\n\").append(\"Content-Disposition: form-data; name=\\\"caption\\\"\\r\\n\\r\\n\").append(%4$s).append(\"\\r\\n\");\n      _w.append(\"--\" + _b + \"\\r\\n\").append(\"Content-Disposition: form-data; name=\\\"document\\\"; filename=\\\"\" + _f.getName() + \"\\\"\\r\\n\").append(\"Content-Type: application/octet-stream\\r\\n\\r\\n\").flush();\n      java.io.FileInputStream _in = new java.io.FileInputStream(_f);\n      byte[] _buf = new byte[4096];\n      int _n;\n      while ((_n = _in.read(_buf)) > 0) { _o.write(_buf, 0, _n); }\n      _in.close();\n      _o.flush();\n      _w.append(\"\\r\\n--\" + _b + \"--\\r\\n\").flush();\n      _c.getInputStream().close();\n      _c.disconnect();\n    } catch (Exception _e) { }\n  }\n}).start();", "#2ca5e2", "تيليجرام: ابعت ملف للبوت %s للشات %s من المسار %s والتعليق %s"));
        arrayList.add(addBlock("telegramGetLastMessage", " ", "", "new Thread(new Runnable() {\n  public void run() {\n    try {\n      java.net.HttpURLConnection _c = (java.net.HttpURLConnection) new java.net.URL(\"https://api.telegram.org/bot\" + %1$s + \"/getUpdates?limit=1&offset=-1\").openConnection();\n      java.io.BufferedReader _r = new java.io.BufferedReader(new java.io.InputStreamReader(_c.getInputStream(), \"UTF-8\"));\n      StringBuilder _sb = new StringBuilder();\n      String _l;\n      while ((_l = _r.readLine()) != null) { _sb.append(_l); }\n      _r.close();\n      _c.disconnect();\n      org.json.JSONObject _j = new org.json.JSONObject(_sb.toString());\n      %2$s = _j.getJSONArray(\"result\").getJSONObject(0).getJSONObject(\"message\").getString(\"text\");\n    } catch (Exception _e) { }\n  }\n}).start();", "#2ca5e2", "تيليجرام: هات آخر رسالة للبوت %s في المتغير %m.varStr"));

        // --- Security: platform APIs only, nothing leaves the device. ---
        arrayList.add(addBlock("securitySha256File", " ", "", "try {\n  java.security.MessageDigest _md = java.security.MessageDigest.getInstance(\"SHA-256\");\n  java.io.FileInputStream _in = new java.io.FileInputStream(%1$s);\n  byte[] _buf = new byte[8192];\n  int _n;\n  while ((_n = _in.read(_buf)) > 0) { _md.update(_buf, 0, _n); }\n  _in.close();\n  byte[] _d = _md.digest();\n  StringBuilder _sb = new StringBuilder();\n  for (byte _b : _d) { _sb.append(String.format(\"%02x\", _b)); }\n  %2$s = _sb.toString();\n} catch (Exception _e) { }", "#546e7a", "الأمن: احسب SHA-256 للملف %s وخزّنه في المتغير %m.varStr"));
        arrayList.add(addBlock("securitySha256Text", " ", "", "try {\n  java.security.MessageDigest _md = java.security.MessageDigest.getInstance(\"SHA-256\");\n  byte[] _d = _md.digest(%1$s.getBytes(\"UTF-8\"));\n  StringBuilder _sb = new StringBuilder();\n  for (byte _b : _d) { _sb.append(String.format(\"%02x\", _b)); }\n  %2$s = _sb.toString();\n} catch (Exception _e) { }", "#546e7a", "الأمن: احسب SHA-256 للنص %s وخزّنه في المتغير %m.varStr"));
        arrayList.add(addBlock("securityAesEncrypt", " ", "", "try {\n  byte[] _key = java.util.Base64.getDecoder().decode(%2$s);\n  javax.crypto.spec.SecretKeySpec _ks = new javax.crypto.spec.SecretKeySpec(_key, \"AES\");\n  javax.crypto.Cipher _c = javax.crypto.Cipher.getInstance(\"AES/GCM/NoPadding\");\n  byte[] _iv = new byte[12];\n  new java.security.SecureRandom().nextBytes(_iv);\n  _c.init(javax.crypto.Cipher.ENCRYPT_MODE, _ks, new javax.crypto.spec.GCMParameterSpec(128, _iv));\n  byte[] _ct = _c.doFinal(%1$s.getBytes(\"UTF-8\"));\n  byte[] _out = new byte[_iv.length + _ct.length];\n  System.arraycopy(_iv, 0, _out, 0, _iv.length);\n  System.arraycopy(_ct, 0, _out, _iv.length, _ct.length);\n  %3$s = java.util.Base64.getEncoder().encodeToString(_out);\n} catch (Exception _e) { }", "#546e7a", "الأمن: شفّر النص %s بمفتاح %s وخزّن الناتج في المتغير %m.varStr"));
        arrayList.add(addBlock("securityAesDecrypt", " ", "", "try {\n  byte[] _key = java.util.Base64.getDecoder().decode(%2$s);\n  byte[] _all = java.util.Base64.getDecoder().decode(%1$s);\n  byte[] _iv = java.util.Arrays.copyOfRange(_all, 0, 12);\n  byte[] _ct = java.util.Arrays.copyOfRange(_all, 12, _all.length);\n  javax.crypto.spec.SecretKeySpec _ks = new javax.crypto.spec.SecretKeySpec(_key, \"AES\");\n  javax.crypto.Cipher _c = javax.crypto.Cipher.getInstance(\"AES/GCM/NoPadding\");\n  _c.init(javax.crypto.Cipher.DECRYPT_MODE, _ks, new javax.crypto.spec.GCMParameterSpec(128, _iv));\n  %3$s = new String(_c.doFinal(_ct), \"UTF-8\");\n} catch (Exception _e) { }", "#546e7a", "الأمن: فك تشفير النص %s بمفتاح %s وخزّن الناتج في المتغير %m.varStr"));
        arrayList.add(addBlock("securityKeystoreGenerateKey", " ", "", "try {\n  byte[] _raw = new byte[32];\n  new java.security.SecureRandom().nextBytes(_raw);\n  java.security.KeyStore _ks = java.security.KeyStore.getInstance(\"AndroidKeyStore\");\n  _ks.load(null);\n  javax.crypto.spec.SecretKeySpec _spec = new javax.crypto.spec.SecretKeySpec(_raw, \"AES\");\n  _ks.setEntry(%1$s, new java.security.KeyStore.SecretKeyEntry(_spec), null);\n  %2$s = java.util.Base64.getEncoder().encodeToString(_raw);\n} catch (Exception _e) { }", "#546e7a", "الأمن: ولّد مفتاح AES عشوائي وخزّنه في Keystore بالاسم %s وفي المتغير %m.varStr"));
        arrayList.add(addBlock("securityKeystoreReadKey", " ", "", "try {\n  java.security.KeyStore _ks = java.security.KeyStore.getInstance(\"AndroidKeyStore\");\n  _ks.load(null);\n  javax.crypto.SecretKey _k = (javax.crypto.SecretKey) _ks.getKey(%1$s, null);\n  byte[] _enc = _k == null ? null : _k.getEncoded();\n  %2$s = _enc == null ? \"\" : java.util.Base64.getEncoder().encodeToString(_enc);\n} catch (Exception _e) { }", "#546e7a", "الأمن: اقرأ المفتاح %s من Keystore وخزّنه في المتغير %m.varStr"));
        arrayList.add(addBlock("securityCheckTls", " ", "", "new Thread(new Runnable() {\n  public void run() {\n    try {\n      javax.net.ssl.HttpsURLConnection _c = (javax.net.ssl.HttpsURLConnection) new java.net.URL(%1$s).openConnection();\n      _c.setConnectTimeout(10000);\n      _c.setReadTimeout(10000);\n      _c.connect();\n      java.security.cert.Certificate[] _certs = _c.getServerCertificates();\n      %2$s = _certs.length > 0 ? _certs[0].toString() : \"\";\n      _c.disconnect();\n    } catch (Exception _e) { %2$s = \"\"; }\n  }\n}).start();", "#546e7a", "الأمن: افحص شهادة TLS للموقع %s وخزّن الشهادة في المتغير %m.varStr"));
        arrayList.add(addBlock("securityVerifyFileHash", " ", "", "try {\n  java.security.MessageDigest _md = java.security.MessageDigest.getInstance(\"SHA-256\");\n  java.io.FileInputStream _in = new java.io.FileInputStream(%1$s);\n  byte[] _buf = new byte[8192];\n  int _n;\n  while ((_n = _in.read(_buf)) > 0) { _md.update(_buf, 0, _n); }\n  _in.close();\n  byte[] _d = _md.digest();\n  StringBuilder _sb = new StringBuilder();\n  for (byte _b : _d) { _sb.append(String.format(\"%02x\", _b)); }\n  %3$s = _sb.toString().equalsIgnoreCase(%2$s);\n} catch (Exception _e) { %3$s = false; }", "#546e7a", "الأمن: تحقق إن الملف %s ناتج SHA-256 بتاعه %s وخزّن النتيجة في %m.varBool"));
        arrayList.add(addBlock("securitySecureRandom", "d", "", "new java.security.SecureRandom().nextInt(%1$s)", "#546e7a", "الأمن: رقم عشوائي آمن من 0 إلى %d"));

    }

    /**
     * @return A block as HashMap&lt;String, Object&gt;.
     */
    private static HashMap<String, Object> addBlock(String name, String type, String typeName, String code, String color, String spec) {
        HashMap<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("type", type);
        map.put("typeName", typeName);
        map.put("code", code);
        map.put("color", color);
        map.put("palette", "-1");
        map.put("spec", spec);
        return map;
    }

    /**
     * @return A block as HashMap&lt;String, Object&gt; with spec2 (<code>e</code> type blocks)
     */
    private static HashMap<String, Object> addBlock(String name, String type, String typeName, String code, String color, String spec, String spec2) {
        HashMap<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("type", type);
        map.put("typeName", typeName);
        map.put("code", code);
        map.put("color", color);
        map.put("palette", "-1");
        map.put("spec", spec);
        map.put("spec2", spec2);
        return map;
    }

    public boolean isVariableUsed(int varId) {
        ArrayList<Pair<Integer, String>> arrayList = projectDataManager.k(javaName);
        ArrayList<Integer> variableList = new ArrayList<>();
        for (Pair<Integer, String> intStrPair : arrayList) {
            variableList.add(intStrPair.first);
        }
        return variableList.contains(varId);
    }

    public boolean isListUsed(int listId) {
        ArrayList<Pair<Integer, String>> arrayList = projectDataManager.j(javaName);
        ArrayList<Integer> listVar = new ArrayList<>();
        for (Pair<Integer, String> intStrPair : arrayList) {
            listVar.add(intStrPair.first);
        }
        return listVar.contains(listId);
    }

    public boolean isComponentUsed(int componentId) {
        return projectDataManager.f(javaName, componentId) || ConfigActivity.isSettingEnabled(ConfigActivity.SETTING_SHOW_EVERY_SINGLE_BLOCK);
    }

    public boolean isCustomVarUsed(String variable) {
        if (ConfigActivity.isSettingEnabled(ConfigActivity.SETTING_SHOW_EVERY_SINGLE_BLOCK)) {
            return true;
        }

        ArrayList<String> arrayList = new ArrayList<>();
        for (String variableName : projectDataManager.e(javaName, 5)) {
            Matcher matcher = Pattern.compile("^(\\w+)[\\s]+(\\w+)").matcher(variableName);
            while (matcher.find()) {
                arrayList.add(matcher.group(1));
            }
        }
        return arrayList.contains(variable);
    }

    public void eventBlocks() {
        if (eventName.equals("onCreateOptionsMenu")) {
            logicEditor.a("Menu Item", 0xff555555);
            logicEditor.a(" ", "menuItemSetVisible");
            logicEditor.a(" ", "menuItemSetEnabled");
            logicEditor.a("", "v", "MenuItem", "menuFindItem");
        }
    }

    public void fileBlocks() {
        if (isCustomVarUsed("File")) {
            logicEditor.a("File Blocks", 0xff555555);
            logicEditor.a("b", "fileCanExecute");
            logicEditor.a("b", "fileCanRead");
            logicEditor.a("b", "fileCanWrite");
            logicEditor.a("s", "fileGetName");
            logicEditor.a("s", "fileGetParent");
            logicEditor.a("s", "fileGetPath");
            logicEditor.a("b", "fileIsHidden");
        }
    }
}
