package pro.sketchware.blocksample;

import android.os.Bundle;
import android.os.Environment;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

import a.a.a.oB;

/**
 * Debug-only: decrypts the newest project's metadata, design and logic files and writes the
 * plain text next to them on external storage, so the on-disk format of a project is known.
 */
public class ProjectFormatDumpActivity extends AppCompatActivity {

    private static final String TAG = "ProjectFormatDump";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        File data = new File(Environment.getExternalStorageDirectory(), ".sketchware");
        File outDir = new File(data, "formatdump");
        //noinspection ResultOfMethodCallIgnored
        outDir.mkdirs();

        File listDir = new File(data, "mysc/list");
        String[] ids = listDir.list();
        String scId = null;
        if (ids != null) {
            for (String id : ids) {
                if (new File(listDir, id).isDirectory()) {
                    scId = id;
                    break;
                }
            }
        }
        Log.i(TAG, "project id: " + scId);
        if (scId == null) {
            finish();
            return;
        }

        dump(new File(listDir, scId + "/project"), new File(outDir, "project.txt"));
        probe(scId);
        dump(new File(data, "data/" + scId + "/view/main.xml"), new File(outDir, "view-main.txt"));
        dump(new File(data, "data/" + scId + "/logic/main"), new File(outDir, "logic-main.txt"));
        dump(new File(data, "bak/" + scId + "/view"), new File(outDir, "bak-view.txt"));
        dump(new File(data, "bak/" + scId + "/logic"), new File(outDir, "bak-logic.txt"));

        // List every file in the project so the template knows what to write.
        StringBuilder tree = new StringBuilder();
        collect(new File(data, "data/" + scId), tree, "");
        collect(new File(listDir, scId), tree, "mysc/list/" + scId + "/");
        try (FileOutputStream out = new FileOutputStream(new File(outDir, "tree.txt"))) {
            out.write(tree.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
        Log.i(TAG, "tree:\n" + tree);
        finish();
    }

    private void probe(String scId) {
        File view = new File(Environment.getExternalStorageDirectory(), ".sketchware/data/" + scId + "/view");
        try {
            byte[] raw = new oB().h(view.getAbsolutePath());
            byte[] plain = raw == null ? null : new oB().b(raw);
            String text = plain == null ? "<null>" : new String(plain, StandardCharsets.UTF_8);
            Log.i(TAG, "PROBE view bytes=" + (raw == null ? -1 : raw.length) + " text=" + text.substring(0, Math.min(200, text.length())));
        } catch (Throwable t) {
            Log.e(TAG, "PROBE failed", t);
        }
    }

    private void collect(File dir, StringBuilder out, String prefix) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isDirectory()) {
                collect(f, out, prefix + f.getName() + "/");
            } else {
                out.append(prefix).append(f.getName()).append(" (").append(f.length()).append(")\n");
            }
        }
    }

    private void dump(File source, File target) {
        if (!source.exists()) {
            Log.i(TAG, "missing: " + source.getAbsolutePath());
            return;
        }
        try {
            byte[] plain = new oB().h(source.getAbsolutePath());
            try (FileOutputStream out = new FileOutputStream(target)) {
                out.write(plain);
            }
            Log.i(TAG, source.getName() + " -> " + plain.length + " bytes");
        } catch (Throwable t) {
            Log.e(TAG, "failed on " + source.getAbsolutePath(), t);
            try (FileInputStream in = new FileInputStream(source); FileOutputStream out = new FileOutputStream(target)) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
            } catch (Exception ignored) {
            }
        }
    }
}
