package pro.sketchware.blocksample;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.besome.sketch.beans.ProjectFileBean;

import java.util.ArrayList;

import a.a.a.jC;

/**
 * Debug-only: opens the real logic editor for one event. The editor activity is not exported, so
 * adb cannot start it directly; this launcher runs inside the app, loads the project's file list
 * the same way the designer does, and starts the editor with the extras it needs.
 */
public class EventEditorLauncherActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String scId = getIntent().getStringExtra("sc_id");
        String xmlName = getIntent().getStringExtra("file_name");
        if (xmlName == null) {
            xmlName = "main.xml";
        }

        ProjectFileBean projectFile = null;
        ArrayList<ProjectFileBean> files = jC.b(scId).b();
        for (ProjectFileBean file : files) {
            if (xmlName.equals(file.getXmlName())) {
                projectFile = file;
                break;
            }
        }
        if (projectFile == null && !files.isEmpty()) {
            projectFile = files.get(0);
        }

        Intent target = new Intent();
        target.setClassName(getPackageName(), "com.besome.sketch.editor.LogicEditorActivity");
        target.putExtra("sc_id", scId);
        target.putExtra("id", getIntent().getStringExtra("id"));
        target.putExtra("event", getIntent().getStringExtra("event"));
        target.putExtra("event_text", getIntent().getStringExtra("event_text"));
        target.putExtra("project_file", projectFile);
        startActivity(target);
        finish();
    }
}
