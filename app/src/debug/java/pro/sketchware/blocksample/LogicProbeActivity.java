package pro.sketchware.blocksample;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;

import com.besome.sketch.beans.BlockBean;

import java.util.ArrayList;

import pro.sketchware.utility.LanguageManager;

/**
 * Debug-only. Reports what the app itself holds for a project's logic when it is opened fresh,
 * so a build that comes out empty can be told apart from a file that was never read.
 */
public class LogicProbeActivity extends Activity {

    private static final String TAG = "LOGICPROBE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LanguageManager.applyLanguage(this);
        String scId = getIntent() != null && getIntent().getStringExtra("sc_id") != null
                ? getIntent().getStringExtra("sc_id") : "703";
        try {
            a.a.a.eC data = a.a.a.jC.a(scId);
            for (String key : new String[]{"MainActivity", "main.xml", "main"}) {
                try {
                    ArrayList<BlockBean> blocks = data.a(key, "onCreate_initializeLogic");
                    StringBuilder codes = new StringBuilder();
                    if (blocks != null) {
                        for (BlockBean b : blocks) {
                            codes.append(b.opCode).append(b.parameters).append(' ');
                        }
                    }
                    Log.i(TAG, "key=" + key + " blocks=" + (blocks == null ? -1 : blocks.size())
                            + " [" + codes + "]");
                } catch (Throwable t) {
                    Log.i(TAG, "key=" + key + " threw " + t);
                }
            }
        } catch (Throwable t) {
            Log.i(TAG, "probe threw " + t);
        }
        finish();
    }
}
