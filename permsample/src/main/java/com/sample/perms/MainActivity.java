package com.sample.perms;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/** Logs, for every permission Sketchware Pro can emit, whether this app holds it on this device. */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "PermSample";

    private static final String[] PERMISSIONS = {
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.READ_MEDIA_VIDEO,
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StringBuilder sb = new StringBuilder();
        for (String permission : PERMISSIONS) {
            boolean granted = checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
            Log.i(TAG, "PERM " + permission + " = " + (granted ? "GRANTED" : "DENIED"));
            sb.append(permission).append(" = ").append(granted ? "GRANTED" : "DENIED").append('\n');
        }
        TextView text = new TextView(this);
        text.setText(sb.toString());
        text.setTextSize(11);
        setContentView(new ScrollView(this) {{ addView(text); }});
    }
}
