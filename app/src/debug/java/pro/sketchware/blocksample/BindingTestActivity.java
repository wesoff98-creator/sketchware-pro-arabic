package pro.sketchware.blocksample;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import a.a.a.ArabicSpecOrder;
import a.a.a.Rs;
import a.a.a.RsArabic;
import a.a.a.Ss;
import a.a.a.lq;
import a.a.a.xB;
import com.besome.sketch.beans.BlockBean;
import mod.hey.studios.editor.manage.block.v2.BlockLoader;
import mod.hey.studios.editor.manage.block.ExtraBlockInfo;
import mod.hilal.saif.blocks.BlocksHandler;
import pro.sketchware.utility.LanguageManager;

/**
 * Debug-only proof that the display-order spec keeps each value attached to the parameter it
 * belongs to. It lays the block out exactly as the editor does (parameters in the order the child
 * views hold them), reads the block back the way saving does, and checks the stored order against
 * the order the block declares. Logs BINDING lines and prints the generated code for the SHA-256
 * block so the values can be seen in their arguments. Never part of a release build.
 */
public class BindingTestActivity extends Activity {

    private static final String TAG = "BINDING";
    private static final String NUMBER = "NUMBER_VALUE";
    private static final String LIST = "LIST_VALUE";
    private boolean failed;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LanguageManager.applyLanguage(this);
        ArabicSpecOrder.enabled = true;
        xB.clearSpecCache();

        Map<String, String> appSpecs = appBlockSpecs();

        check("addListInt", " ", Arrays.asList(NUMBER, LIST), appSpecs, true);
        check("addListInt", " ", Arrays.asList(NUMBER, LIST), appSpecs, false);
        check("securitySha256Text", " ", Arrays.asList(NUMBER, LIST), appSpecs, true);
        // The SHA-256 template carries its own %02x, so the generated line is shown from a block
        // whose template is a plain two-argument call.
        check("fileutilcopydir", " ", Arrays.asList(NUMBER, LIST), appSpecs, true);
        // Shapes the two-parameter case does not cover: three parameters, and a block with two
        // dropdowns plus two fields.
        check("securityAesEncrypt", " ",
                Arrays.asList("FIELD_1", "FIELD_2", "FIELD_3"), appSpecs, true);
        check("locationManagerRequestLocationUpdates", " ",
                Arrays.asList("DROPDOWN_1", "DROPDOWN_2", "FIELD_1", "FIELD_2"), appSpecs, true);

        // Condition 3 and 4: an existing project stores its parameters in logical order. Opening it
        // lays them into the reversed views and saving reads them back; pasting clones the stored
        // bean into a new block. Both must leave the stored values exactly as they were.
        roundTrip("addListInt", Arrays.asList("111", "222"), appSpecs);
        roundTrip("securityAesEncrypt", Arrays.asList("111", "222", "333"), appSpecs);

        projectProbe();
        fileLayer();

        dumpSpecOrder();
        Log.i(TAG, failed ? "RESULT FAIL" : "RESULT PASS");
        finish();
    }

    /**
     * @param subclass true to save through RsArabic, false to save through the plain closed class,
     *                 which is the behaviour before the fix and must come out reversed.
     */
    private void check(String opCode, String type, List<String> logical, Map<String, String> appSpecs, boolean subclass) {
        String spec = appSpecs.containsKey(opCode) ? appSpecs.get(opCode) : "";
        Rs block = subclass
                ? new RsArabic(this, -1, spec, type, "", opCode)
                : new Rs(this, -1, spec, type, "", opCode);

        List<String> viewOrder = ArabicSpecOrder.viewOrder(opCode, new ArrayList<>(logical));
        int filled = 0;
        for (int i = 0; i < viewOrder.size() && i < block.V.size(); i++) {
            if (block.V.get(i) instanceof Ss) {
                ((Ss) block.V.get(i)).setArgValue(viewOrder.get(i));
                filled++;
            }
        }

        BlockBean bean = block.getBean();
        List<String> declared = lq.a(opCode);
        boolean pass = bean.parameters.equals(logical);
        if (subclass) {
            failed |= !pass;
        }
        Log.i(TAG, opCode + (subclass ? " saved-through-subclass" : " saved-through-closed-class")
                + " filled=" + filled
                + " declared=" + declared
                + " stored=" + bean.parameters
                + " expected=" + logical
                + " -> " + (pass ? "PASS" : "FAIL"));

        if (subclass && pass && "fileutilcopydir".equals(opCode)) {
            try {
                ExtraBlockInfo info = BlockLoader.getBlockInfo(opCode);
                Log.i(TAG, "generated: " + String.format(info.getCode(), bean.parameters.toArray(new Object[0])).trim());
            } catch (Throwable t) {
                Log.i(TAG, "generated: could not format code: " + t);
            }
        }
        if (subclass && pass && "securitySha256Text".equals(opCode)) {
            try {
                ExtraBlockInfo info = BlockLoader.getBlockInfo(opCode);
                String code = String.format(info.getCode(), bean.parameters.toArray(new Object[0]));
                for (String line : code.split("\n")) {
                    if (line.contains(NUMBER) || line.contains(LIST)) {
                        Log.i(TAG, "generated: " + line.trim());
                    }
                }
            } catch (Throwable t) {
                Log.i(TAG, "generated: could not format code: " + t);
            }
        }
    }

    /**
     * The on-disk path a user's own project takes: put a block with two known values into a
     * project through the app's own project data, save it the way the editor does, then read the
     * encrypted logic file back and decrypt it here. Proves the values survive the file layer.
     */
    private void fileLayer() {
        try {
            String scId = "700";
            a.a.a.eC data = a.a.a.jC.a(scId);
            String eventKey = "textview1_initializeLogic";
            BlockBean bean = new BlockBean();
            bean.id = "1";
            bean.opCode = "addListInt";
            bean.type = " ";
            bean.typeName = "";
            bean.spec = "";
            bean.parameters = new ArrayList<>(Arrays.asList("111", "222"));
            ArrayList<BlockBean> blocks = new ArrayList<>();
            blocks.add(bean);

            // The template's screen may be named either way; register the block under both so the
            // save has something to write whichever name the loaded project uses.
            data.a("MainActivity", eventKey, blocks);
            data.a("main", eventKey, blocks);
            data.k();
            data.a();

            java.io.File file = new java.io.File(android.os.Environment.getExternalStorageDirectory(),
                    ".sketchware/data/" + scId + "/logic");
            byte[] raw = new byte[(int) file.length()];
            java.io.FileInputStream in = new java.io.FileInputStream(file);
            int read = in.read(raw);
            in.close();

            String plain = decrypt(raw);
            int first = plain.indexOf("111");
            int second = plain.indexOf("222");
            boolean pass = read > 0 && first >= 0 && second > 0 && first < second;
            failed |= !pass;
            Log.i(TAG, "file-layer bytes=" + read + " firstValueAt=" + first + " secondValueAt=" + second
                    + " -> " + (pass ? "PASS" : "FAIL"));
            Log.i(TAG, "file-layer plain=" + plain.substring(0, Math.min(700, plain.length())));
        } catch (Throwable t) {
            failed = true;
            Log.i(TAG, "file-layer threw " + t);
        }
    }

    /** What the app's own project model holds for the template's screen. */
    private void projectProbe() {
        try {
            a.a.a.eC data = a.a.a.jC.a("700");
            Log.i(TAG, "probe model keys=" + data.c.keySet());
            for (String key : data.c.keySet()) {
                java.util.ArrayList<com.besome.sketch.beans.ViewBean> views = data.c.get(key);
                Log.i(TAG, "probe key=" + key + " views=" + (views == null ? -1 : views.size()));
                if (views != null) {
                    for (com.besome.sketch.beans.ViewBean v : views) {
                        Log.i(TAG, "probe view id=" + v.id + " type=" + v.type);
                    }
                }
            }
        } catch (Throwable t) {
            Log.i(TAG, "probe threw " + t);
        }
    }

    private String decrypt(byte[] data) throws Exception {
        javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance("AES/CBC/PKCS5Padding");
        byte[] key = "sketchwaresecure".getBytes("UTF-8");
        cipher.init(javax.crypto.Cipher.DECRYPT_MODE, new javax.crypto.spec.SecretKeySpec(key, "AES"),
                new javax.crypto.spec.IvParameterSpec(key));
        return new String(cipher.doFinal(data), "UTF-8");
    }

    /** Opens a stored bean into a block and saves it again, then does the same for a pasted copy. */
    private void roundTrip(String opCode, List<String> stored, Map<String, String> appSpecs) {
        String spec = appSpecs.containsKey(opCode) ? appSpecs.get(opCode) : "";
        try {
            Rs block = new RsArabic(this, -1, spec, " ", "", opCode);
            fill(block, ArabicSpecOrder.viewOrder(opCode, new ArrayList<>(stored)));
            BlockBean saved = block.getBean();
            boolean pass = saved.parameters.equals(stored);
            failed |= !pass;
            Log.i(TAG, "round-trip open-and-save " + opCode + " stored=" + stored
                    + " after=" + saved.parameters + " -> " + (pass ? "PASS" : "FAIL"));

            BlockBean clone = saved.clone();
            Rs pasted = new RsArabic(this, -1, spec, " ", "", opCode);
            fill(pasted, ArabicSpecOrder.viewOrder(opCode, new ArrayList<>(clone.parameters)));
            BlockBean pastedBean = pasted.getBean();
            boolean pastePass = pastedBean.parameters.equals(stored);
            failed |= !pastePass;
            Log.i(TAG, "round-trip paste " + opCode + " stored=" + stored
                    + " after=" + pastedBean.parameters + " -> " + (pastePass ? "PASS" : "FAIL"));
        } catch (Throwable t) {
            failed = true;
            Log.i(TAG, "round-trip " + opCode + " threw " + t);
        }
    }

    private void fill(Rs block, List<String> values) {
        for (int i = 0; i < values.size() && i < block.V.size(); i++) {
            if (block.V.get(i) instanceof Ss) {
                ((Ss) block.V.get(i)).setArgValue(values.get(i));
            }
        }
    }

    /**
     * Writes the spec-order map the repo keeps as documentation: every registered spec as it is
     * authored (reading order) next to what the block view is handed (display order).
     */
    private void dumpSpecOrder() {
        try {
            ArabicSpecOrder.enabled = false;
            xB.clearSpecCache();
            Map<String, String> original = new java.util.TreeMap<>(xB.allSpecs(this));
            ArabicSpecOrder.enabled = true;
            xB.clearSpecCache();
            Map<String, String> display = new java.util.TreeMap<>(xB.allSpecs(this));

            StringBuilder json = new StringBuilder("{\n");
            boolean first = true;
            for (Map.Entry<String, String> entry : original.entrySet()) {
                String key = entry.getKey();
                if (!display.containsKey(key)) continue;
                if (!first) json.append(",\n");
                first = false;
                json.append("  ").append(org.json.JSONObject.quote(key)).append(": {")
                        .append("\"authored\": ").append(org.json.JSONObject.quote(entry.getValue())).append(", ")
                        .append("\"display\": ").append(org.json.JSONObject.quote(display.get(key)))
                        .append("}");
            }
            json.append("\n}\n");

            java.io.File dir = getExternalFilesDir(null);
            java.io.File out = new java.io.File(dir, "spec-order.json");
            java.io.FileWriter writer = new java.io.FileWriter(out, false);
            writer.write(json.toString());
            writer.close();
            Log.i(TAG, "spec-order written to " + out.getAbsolutePath() + " entries=" + original.size());
        } catch (Throwable t) {
            Log.i(TAG, "spec-order dump failed: " + t);
        }
    }

    private Map<String, String> appBlockSpecs() {
        Map<String, String> specs = new HashMap<>();
        try {
            ArrayList<HashMap<String, Object>> list = new ArrayList<>();
            BlocksHandler.builtInBlocks(list);
            for (HashMap<String, Object> map : list) {
                Object name = map.get("name");
                Object spec = map.get("spec");
                if (name instanceof String && spec instanceof String) {
                    specs.put((String) name, (String) spec);
                }
            }
        } catch (Throwable ignored) {
        }
        return specs;
    }
}
