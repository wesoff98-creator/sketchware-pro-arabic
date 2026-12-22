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
