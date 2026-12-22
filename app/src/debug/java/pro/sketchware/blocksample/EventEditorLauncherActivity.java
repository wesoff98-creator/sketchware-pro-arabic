package pro.sketchware.blocksample;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * Debug-only: opens the real logic editor for one event. The editor activity is not exported, so
 * adb cannot start it directly; this launcher runs inside the app and starts it there.
 */
public class EventEditorLauncherActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent target = new Intent();
        target.setClassName(getPackageName(), "com.besome.sketch.editor.LogicEditorActivity");
        copyExtra(target, "sc_id");
        copyExtra(target, "id");
        copyExtra(target, "event");
        copyExtra(target, "event_text");
        startActivity(target);
        finish();
    }

    private void copyExtra(Intent target, String key) {
        String value = getIntent().getStringExtra(key);
        if (value != null) {
            target.putExtra(key, value);
        }
    }
}
