package pro.sketchware.blocksample;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;

import com.besome.sketch.beans.BlockBean;

import java.util.ArrayList;
import java.util.Arrays;

import pro.sketchware.utility.LanguageManager;

/**
 * Debug-only. Puts two blocks into a ready-made project through the app's own project data and
 * saves them the way the logic editor saves, so the project's logic file is written by the app
 * itself and not reconstructed outside it.
 *
 * <p>The blocks are the ones that ask for the camera and then open it: a permission block followed
 * by a call to the camera. Nothing here writes the file directly; it only asks the app to save, and
 * then reads back what the app wrote.
 */
public class LogicSeedActivity extends Activity {

    private static final String TAG = "SEED";
    private static final String SC_ID = "703";
    private static final String JAVA_NAME = "MainActivity";
    private static final String EVENT = "onCreate_initializeLogic";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LanguageManager.applyLanguage(this);
        try {
            a.a.a.eC data = a.a.a.jC.a(SC_ID);
            ArrayList<BlockBean> blocks = new ArrayList<>();

            BlockBean permission = new BlockBean();
            permission.id = "1";
            permission.opCode = "addPermission";
            permission.type = " ";
            permission.typeName = "";
            permission.spec = "";
            permission.parameters = new ArrayList<>(Arrays.asList("CAMERA"));
            permission.nextBlock = 1;
            blocks.add(permission);

            BlockBean open = new BlockBean();
            open.id = "2";
            open.opCode = "addSourceDirectly";
            open.type = " ";
            open.typeName = "";
            open.spec = "";
            open.parameters = new ArrayList<>(Arrays.asList("android.hardware.Camera.open();"));
            open.nextBlock = -1;
            blocks.add(open);

            data.a(JAVA_NAME, EVENT, blocks);
            data.k();
            data.a();

            java.io.File file = new java.io.File(android.os.Environment.getExternalStorageDirectory(),
                    ".sketchware/data/" + SC_ID + "/logic");
            byte[] raw = new byte[(int) file.length()];
            java.io.FileInputStream in = new java.io.FileInputStream(file);
            int read = in.read(raw);
            in.close();
            String plain = decrypt(raw);
            Log.i(TAG, "saved bytes=" + read + " hasCameraPermissionBlock=" + plain.contains("addPermission")
                    + " hasCameraCall=" + plain.contains("Camera.open"));
            Log.i(TAG, "plain=" + plain.substring(0, Math.min(900, plain.length())));
        } catch (Throwable t) {
            Log.i(TAG, "seed threw " + t);
        }
        finish();
    }

    private String decrypt(byte[] data) throws Exception {
        javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance("AES/CBC/PKCS5Padding");
        byte[] key = "sketchwaresecure".getBytes("UTF-8");
        cipher.init(javax.crypto.Cipher.DECRYPT_MODE, new javax.crypto.spec.SecretKeySpec(key, "AES"),
                new javax.crypto.spec.IvParameterSpec(key));
        return new String(cipher.doFinal(data), "UTF-8");
    }
}
