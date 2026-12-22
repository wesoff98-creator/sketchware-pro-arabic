package pro.sketchware.blocksample;

import android.os.Bundle;
import android.os.Environment;

import androidx.appcompat.app.AppCompatActivity;

import com.besome.sketch.tools.CompileLogActivity;
import android.content.Intent;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Debug-only: writes a sample failing build log where the app expects the last compile log and
 * opens the compile log screen with it, so the Arabic explanation can be seen on the real screen.
 */
public class CompileLogSampleActivity extends AppCompatActivity {

    private static final String SAMPLE_LOG =
            "MainActivity.java:41: error: cannot find symbol\n"
            + "  symbol:   variable counter\n"
            + "  location: class MainActivity\n"
            + "MainActivity.java:52: error: reached end of file while parsing\n"
            + "2 errors\n"
            + "BUILD FAILED in 14s\n";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String scId = "999";
        File dir = new File(Environment.getExternalStorageDirectory(), ".sketchware/data/" + scId);
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        try (FileOutputStream out = new FileOutputStream(new File(dir, "compile_log"))) {
            out.write(SAMPLE_LOG.getBytes("UTF-8"));
        } catch (Exception ignored) {
        }

        Intent intent = new Intent(this, CompileLogActivity.class);
        intent.putExtra("sc_id", scId);
        intent.putExtra("showingLastError", true);
        startActivity(intent);
        finish();
    }
}
