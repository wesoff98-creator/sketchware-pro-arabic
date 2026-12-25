package pro.sketchware.blocksample;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;

import com.besome.sketch.beans.BlockBean;

import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;

import pro.sketchware.utility.LanguageManager;

/**
 * Debug-only. Puts two blocks into a ready-made project through the app's own project data and
 * finds the call that makes the app write its logic file, so the file is the app's own output.
 *
 * <p>The blocks are the camera permission block and a call that opens the camera. This activity
 * never writes the file itself: it hands the blocks to the project data, reads them back to prove
 * the model took them, then calls the project data's own save candidates one at a time and reports
 * the file after each one.
 */
public class LogicSeedActivity extends Activity {

    private static final String TAG = "SEED";
    private static final String SC_ID = "703";
    private static final String JAVA_NAME = "MainActivity.java";
    private static final String EVENT = "onCreate_initializeLogic";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LanguageManager.applyLanguage(this);
        File file = new File(android.os.Environment.getExternalStorageDirectory(),
                ".sketchware/data/" + SC_ID + "/logic");
        try {
            a.a.a.eC data = a.a.a.jC.a(SC_ID);
            ArrayList<BlockBean> blocks = new ArrayList<>();

            BlockBean permission = new BlockBean();
            permission.id = "0";
            permission.opCode = "addPermission";
            permission.type = " ";
            permission.typeName = "";
            permission.spec = "بلوك أوامر الأذونات: ضيف %m.Permission";
            permission.parameters = new ArrayList<>(Arrays.asList("ACCESS_FINE_LOCATION"));
            permission.nextBlock = 1;
            blocks.add(permission);

            BlockBean open = new BlockBean();
            open.id = "1";
            open.opCode = "addSourceDirectly";
            open.type = " ";
            open.typeName = "";
            open.spec = "ضيف كود مباشر %s.inputOnly";
            open.parameters = new ArrayList<>(Arrays.asList(
                    "((android.location.LocationManager)getSystemService(android.content.Context.LOCATION_SERVICE)).getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER);"));
            open.nextBlock = -1;
            blocks.add(open);

            data.a(JAVA_NAME, EVENT, blocks);
            ArrayList<BlockBean> readBack = data.a(JAVA_NAME, EVENT);
            Log.i(TAG, "model read-back size=" + (readBack == null ? -1 : readBack.size())
                    + " file before=" + file.length());

            // The project data's own save candidates, in the order that cannot lose the blocks:
            // a() and j() first, k() last. The file is read after each one, so the log says which
            // call wrote it even if a later call removes it again.
            for (String name : new String[]{"a", "j", "k"}) {
                Method target = null;
                for (Method m : data.getClass().getDeclaredMethods()) {
                    if (m.getName().equals(name) && m.getParameterCount() == 0
                            && m.getReturnType() == void.class) {
                        target = m;
                        break;
                    }
                }
                if (target == null) {
                    Log.i(TAG, "call " + name + "() not found");
                    continue;
                }
                try {
                    target.setAccessible(true);
                    target.invoke(data);
                } catch (Throwable t) {
                    Log.i(TAG, "call " + name + "() threw " + t.getCause());
                }
                String plain = decrypt(read(file));
                Log.i(TAG, "after " + name + "() bytes=" + file.length()
                        + " hasPermissionBlock=" + plain.contains("addPermission")
                        + " hasGuardedCall=" + plain.contains("getLastKnownLocation"));
            }

            // What the app's own generator makes of these blocks, in the same session and with no
            // file involved: the exact Java a build would compile.
            try {
                a.a.a.yq config = new a.a.a.yq(this, SC_ID);
                String src = config.getFileSrc("MainActivity.java", a.a.a.jC.b(SC_ID),
                        a.a.a.jC.a(SC_ID), a.a.a.jC.c(SC_ID));
                Log.i(TAG, "generated MainActivity.java length=" + src.length());
                int printed = 0;
                for (String line : src.split("\n")) {
                    if (printed++ > 200) break;
                    Log.i(TAG, "  gen| " + line);
                }
            } catch (Throwable t) {
                Log.i(TAG, "generate threw " + t);
            }

            // A trailing line the reader can flush the last event on: without one, the last event
            // in the file is never handed over.
            try {
                byte[] body = read(file);
                String text = decrypt(body);
                if (!text.endsWith("@end")) {
                    String withSentinel = text + "@end_\n";
                    java.io.FileOutputStream out = new java.io.FileOutputStream(file);
                    out.write(encrypt(withSentinel));
                    out.close();
                    Log.i(TAG, "wrote a trailing marker, bytes=" + file.length());
                    for (String loader : new String[]{"f", "e"}) {
                        for (Method m : data.getClass().getDeclaredMethods()) {
                            if (m.getName().equals(loader) && m.getParameterCount() == 0
                                    && m.getReturnType() == void.class) {
                                m.setAccessible(true);
                                m.invoke(data);
                                break;
                            }
                        }
                        ArrayList<BlockBean> got = data.a("MainActivity.java", EVENT);
                        Log.i(TAG, "with marker, via " + loader + "() blocks="
                                + (got == null ? -1 : got.size()));
                    }
                }
            } catch (Throwable t) {
                Log.i(TAG, "marker test threw " + t);
            }

            String plain = decrypt(read(file));
            Log.i(TAG, "saved bytes=" + file.length()
                    + " hasCameraPermissionBlock=" + plain.contains("addPermission")
                    + " hasGuardedCall=" + plain.contains("getLastKnownLocation"));

            // Does the app read back the file it just wrote? Load it with the app's own load call
            // and count what comes out, so a file the app cannot read is told apart from a project
            // open that never loads the file at all.
            for (String loader : new String[]{"f", "e"}) {
                Method load = null;
                for (Method m : data.getClass().getDeclaredMethods()) {
                    if (m.getName().equals(loader) && m.getParameterCount() == 0
                            && m.getReturnType() == void.class) {
                        load = m;
                        break;
                    }
                }
                if (load == null) continue;
                try {
                    load.setAccessible(true);
                    load.invoke(data);
                } catch (Throwable t) {
                    Log.i(TAG, "load " + loader + "() threw " + t.getCause());
                    continue;
                }
                for (String key : new String[]{"MainActivity.java", "MainActivity"}) {
                    try {
                        ArrayList<BlockBean> got = data.a(key, EVENT);
                        StringBuilder codes = new StringBuilder();
                        if (got != null) {
                            for (BlockBean b : got) codes.append(b.opCode).append(' ');
                        }
                        Log.i(TAG, "round-trip via " + loader + "() key=" + key
                                + " blocks=" + (got == null ? -1 : got.size()) + " [" + codes + "]");
                    } catch (Throwable t) {
                        Log.i(TAG, "round-trip key=" + key + " threw " + t);
                    }
                }
            }
            Log.i(TAG, "plain=" + plain.substring(0, Math.min(900, plain.length())));
        } catch (Throwable t) {
            Log.i(TAG, "seed threw " + t);
        }
        finish();
    }

    private byte[] encrypt(String text) throws Exception {
        javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance("AES/CBC/PKCS5Padding");
        byte[] key = "sketchwaresecure".getBytes("UTF-8");
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, new javax.crypto.spec.SecretKeySpec(key, "AES"),
                new javax.crypto.spec.IvParameterSpec(key));
        return cipher.doFinal(text.getBytes("UTF-8"));
    }

    private byte[] read(File file) throws Exception {
        byte[] raw = new byte[(int) file.length()];
        java.io.FileInputStream in = new java.io.FileInputStream(file);
        int read = in.read(raw);
        in.close();
        return read == raw.length ? raw : Arrays.copyOf(raw, Math.max(read, 0));
    }

    private String decrypt(byte[] data) {
        try {
            javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance("AES/CBC/PKCS5Padding");
            byte[] key = "sketchwaresecure".getBytes("UTF-8");
            cipher.init(javax.crypto.Cipher.DECRYPT_MODE, new javax.crypto.spec.SecretKeySpec(key, "AES"),
                    new javax.crypto.spec.IvParameterSpec(key));
            return new String(cipher.doFinal(data), "UTF-8");
        } catch (Throwable t) {
            return "";
        }
    }
}
