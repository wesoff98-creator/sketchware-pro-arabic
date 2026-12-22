package pro.sketchware.blocksample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import a.a.a.ArabicSpecOrder;
import a.a.a.Rs;
import a.a.a.xB;
import mod.hilal.saif.blocks.BlocksHandler;
import pro.sketchware.utility.LanguageManager;

/**
 * Debug-only screen for the Arabic word-order pilot. Each pilot block is rendered twice, once with
 * the spec as it ships today ("قبل") and once with the pilot's display-order spec ("بعد"), so a
 * single screenshot shows both. Never part of a release build.
 */
public class BlockSampleActivity extends AppCompatActivity {

    private static final String[][] PILOT = {
            {"doToast", " "},
            {"copyToClipboard", " "},
            {"addListInt", " "},
            {"calendarSetTime", " "},
            {"setVisible", " "},
            {"dialogCancelButton", " "},
            {"bluetoothConnectGetRandomUuid", " "},
            {"securitySha256Text", " "},
            {"initializeLogic", " "},
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // The block words come from the Arabic string resources; this screen is launched directly,
        // so make sure the app language is applied instead of falling back to the system one.
        LanguageManager.applyLanguage(this);

        // Build every "before" block with the pilot switched off, then every "after" block with it
        // on. The spec cache has to be dropped between the two passes, otherwise the first pass
        // would bake its specs into the second.
        View[] before = new View[PILOT.length];
        ArabicSpecOrder.enabled = false;
        xB.clearSpecCache();
        Map<String, String> beforeSpecs = appBlockSpecs();
        for (int i = 0; i < PILOT.length; i++) {
            before[i] = block(PILOT[i][0], PILOT[i][1], beforeSpecs);
        }

        View[] after = new View[PILOT.length];
        ArabicSpecOrder.enabled = true;
        xB.clearSpecCache();
        Map<String, String> afterSpecs = appBlockSpecs();
        for (int i = 0; i < PILOT.length; i++) {
            after[i] = block(PILOT[i][0], PILOT[i][1], afterSpecs);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(16, 64, 16, 32);
        root.addView(caption("ترتيب الكلمات داخل البلوك: قبل وبعد"));
        for (int i = 0; i < PILOT.length; i++) {
            root.addView(caption(PILOT[i][0]));
            root.addView(caption("قبل"));
            root.addView(before[i]);
            root.addView(caption("بعد"));
            root.addView(after[i]);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);
    }

    /** A block view exactly as the editor builds it: inside a container laid out left to right. */
    private ViewGroup block(String opCode, String type, Map<String, String> appSpecs) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        container.setGravity(Gravity.START);
        container.setPadding(4, 4, 4, 4);
        String spec = appSpecs.containsKey(opCode) ? appSpecs.get(opCode) : "";
        Rs block = new Rs(this, -1, spec, type, "", opCode);
        block.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        container.addView(block, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return container;
    }

    /**
     * The specs of the app's own block sets (the security and Telegram blocks), rebuilt from their
     * registration code on every pass. BlockLoader caches them in a static list, which would hide
     * the difference between the two passes, so the sample reads the registration directly.
     */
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

    private TextView caption(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(14);
        view.setTextColor(Color.BLACK);
        view.setGravity(Gravity.START);
        view.setPadding(0, 10, 0, 4);
        return view;
    }
}
