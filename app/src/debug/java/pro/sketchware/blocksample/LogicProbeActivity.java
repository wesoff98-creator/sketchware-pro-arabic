package pro.sketchware.blocksample;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pro.sketchware.utility.LanguageManager;

/**
 * Debug-only. Reports what the app itself holds for a project's logic when it is opened fresh, and
 * which of the project data's own load calls fills it, so a build that comes out empty can be told
 * apart from a file that was never read.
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
            dump("after open", data);
            // The project data's own load calls, run one at a time, to see which one fills the
            // logic from the file that is on disk.
            for (String name : new String[]{"e", "f", "g", "h"}) {
                Method target = null;
                for (Method m : data.getClass().getDeclaredMethods()) {
                    if (m.getName().equals(name) && m.getParameterCount() == 0
                            && m.getReturnType() == void.class) {
                        target = m;
                        break;
                    }
                }
                if (target == null) continue;
                try {
                    target.setAccessible(true);
                    target.invoke(data);
                } catch (Throwable t) {
                    Log.i(TAG, "call " + name + "() threw " + t.getCause());
                    continue;
                }
                dump("after " + name + "()", data);
            }
        } catch (Throwable t) {
            Log.i(TAG, "probe threw " + t);
        }
        finish();
    }

    private void dump(String when, Object data) {
        try {
            for (Field f : data.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                Object v = f.get(data);
                if (!(v instanceof HashMap)) continue;
                Map<?, ?> map = (Map<?, ?>) v;
                if (map.isEmpty()) continue;
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<?, ?> e : map.entrySet()) {
                    Object val = e.getValue();
                    if (val instanceof Map) {
                        sb.append(e.getKey()).append("={");
                        for (Map.Entry<?, ?> inner : ((Map<?, ?>) val).entrySet()) {
                            Object iv = inner.getValue();
                            sb.append(inner.getKey()).append(':')
                              .append(iv instanceof List ? ((List<?>) iv).size() : String.valueOf(iv))
                              .append(' ');
                        }
                        sb.append("} ");
                    } else if (val instanceof List) {
                        sb.append(e.getKey()).append('=').append(((List<?>) val).size()).append(' ');
                    } else {
                        sb.append(e.getKey()).append('=').append(val).append(' ');
                    }
                }
                Log.i(TAG, when + " field=" + f.getName() + " " + sb);
            }
        } catch (Throwable t) {
            Log.i(TAG, when + " dump threw " + t);
        }
    }
}
