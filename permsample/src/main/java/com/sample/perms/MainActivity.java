package com.sample.perms;

import android.Manifest;
import android.content.ContentResolver;
import android.content.pm.PackageManager;
import android.hardware.Camera;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * Two jobs in one activity.
 *
 * <p>With no extra, it logs, for every permission Sketchware Pro can emit, whether this app holds
 * it on this device.
 *
 * <p>With {@code --es perm android.permission.CAMERA} it asks for that one permission at runtime,
 * up to three times, and after every answer it touches the resource the permission guards, inside a
 * try/catch. That is the sequence that crashes apps on Android 15: a denial, or a permanent denial
 * after two refusals, followed by code that uses the resource anyway. Nothing here is allowed to
 * throw out of the activity; every touch logs either ok or the exception it caught.
 */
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

    private static final int REQUEST = 1001;
    private static final int ATTEMPTS = 3;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<String> lines = new ArrayList<>();
    private String target;
    private int attempt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        target = getIntent() == null ? null : getIntent().getStringExtra("perm");
        if (target != null) {
            ask();
        } else {
            for (String permission : PERMISSIONS) {
                boolean granted = checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
                Log.i(TAG, "PERM " + permission + " = " + (granted ? "GRANTED" : "DENIED"));
                lines.add(permission + " = " + (granted ? "GRANTED" : "DENIED"));
            }
        }
        show();
    }

    private void ask() {
        attempt++;
        boolean granted = checkSelfPermission(target) == PackageManager.PERMISSION_GRANTED;
        Log.i(TAG, "REQ " + target + " #" + attempt + " held=" + granted);
        lines.add("REQ " + target + " #" + attempt);
        show();
        if (granted) {
            Log.i(TAG, "RES " + target + " #" + attempt + " = granted (already)");
            touch();
            return;
        }
        requestPermissions(new String[]{target}, REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST || target == null) {
            return;
        }
        boolean granted = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        boolean empty = grantResults.length == 0;
        Log.i(TAG, "RES " + target + " #" + attempt + " = " + (granted ? "granted" : "denied")
                + (empty ? " (empty result)" : ""));
        lines.add("RES #" + attempt + " = " + (granted ? "granted" : "denied") + (empty ? " (empty)" : ""));
        show();
        touch();
        if (!granted && attempt < ATTEMPTS) {
            handler.postDelayed(this::ask, 2500);
        } else {
            Log.i(TAG, "DONE " + target + " after " + attempt + " requests");
        }
    }

    /** Uses the resource the permission guards, and never lets a refusal become a crash. */
    private void touch() {
        String result;
        try {
            switch (target) {
                case Manifest.permission.CAMERA: {
                    Camera camera = Camera.open();
                    result = camera == null ? "ok (no camera)" : "ok";
                    if (camera != null) camera.release();
                    break;
                }
                case Manifest.permission.RECORD_AUDIO: {
                    MediaRecorder recorder = new MediaRecorder();
                    recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
                    recorder.release();
                    result = "ok";
                    break;
                }
                case Manifest.permission.ACCESS_FINE_LOCATION:
                case Manifest.permission.ACCESS_COARSE_LOCATION: {
                    android.location.LocationManager manager =
                            (android.location.LocationManager) getSystemService(LOCATION_SERVICE);
                    result = "ok " + (manager == null ? "no service"
                            : manager.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER));
                    break;
                }
                case Manifest.permission.READ_CONTACTS:
                case Manifest.permission.WRITE_CONTACTS: {
                    ContentResolver resolver = getContentResolver();
                    android.database.Cursor cursor = resolver.query(ContactsContract.Contacts.CONTENT_URI,
                            new String[]{ContactsContract.Contacts._ID}, null, null, null);
                    int count = cursor == null ? -1 : cursor.getCount();
                    if (cursor != null) cursor.close();
                    result = "ok " + count;
                    break;
                }
                case Manifest.permission.READ_SMS: {
                    android.database.Cursor cursor = getContentResolver().query(
                            android.net.Uri.parse("content://sms/inbox"),
                            new String[]{"_id"}, null, null, null);
                    int count = cursor == null ? -1 : cursor.getCount();
                    if (cursor != null) cursor.close();
                    result = "ok " + count;
                    break;
                }
                case Manifest.permission.SEND_SMS:
                case Manifest.permission.CALL_PHONE:
                    // Sending or dialling for real is a side effect nobody asked for; the guarded
                    // call is not made, and that is recorded rather than hidden.
                    result = "skipped (would send or dial)";
                    break;
                case Manifest.permission.READ_PHONE_STATE: {
                    TelephonyManager manager = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
                    result = "ok " + (manager == null ? "no service" : manager.getSimOperator());
                    break;
                }
                case Manifest.permission.BLUETOOTH_CONNECT:
                case Manifest.permission.BLUETOOTH_SCAN: {
                    android.bluetooth.BluetoothAdapter adapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter();
                    result = adapter == null ? "ok (no adapter)" : "ok " + adapter.getBondedDevices().size();
                    break;
                }
                case Manifest.permission.POST_NOTIFICATIONS:
                    result = "ok " + NotificationManagerCompat.from(this).areNotificationsEnabled();
                    break;
                case Manifest.permission.READ_MEDIA_IMAGES:
                case Manifest.permission.READ_MEDIA_AUDIO:
                case Manifest.permission.READ_MEDIA_VIDEO: {
                    android.database.Cursor cursor = getContentResolver().query(
                            MediaStore.Files.getContentUri("external"), new String[]{"_id"}, null, null, null);
                    int count = cursor == null ? -1 : cursor.getCount();
                    if (cursor != null) cursor.close();
                    result = "ok " + count;
                    break;
                }
                default:
                    result = "nothing to touch";
            }
        } catch (Throwable thrown) {
            result = "threw " + thrown.getClass().getSimpleName();
        }
        Log.i(TAG, "TOUCH " + target + " = " + result);
        lines.add("TOUCH = " + result);
        show();
    }

    private void show() {
        StringBuilder builder = new StringBuilder();
        for (String line : lines) {
            builder.append(line).append('\n');
        }
        TextView text = new TextView(this);
        text.setText(builder.toString());
        text.setTextSize(11);
        setContentView(new ScrollView(this) {{ addView(text); }});
    }
}
