package com.sample.camera;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Reproduces the exact permission flow Sketchware Pro generates for a project that has a Camera
 * component (see pro/sketchware/control/logic/PermissionManager.writePermission): the activity
 * requests CAMERA + READ_EXTERNAL_STORAGE + WRITE_EXTERNAL_STORAGE when any of them is denied,
 * and runs initializeLogic from the result callback.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "CamSample";

    @Override
    protected void onCreate(Bundle _savedInstanceState) {
        super.onCreate(_savedInstanceState);
        Log.i(TAG, "onCreate");
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        Button shoot = new Button(this);
        shoot.setText("Take picture");
        shoot.setOnClickListener(v -> takePicture());
        root.addView(shoot);
        setContentView(root);

        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED
                || checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_DENIED
                || checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_DENIED) {
            Log.i(TAG, "requesting CAMERA+READ+WRITE (generated behaviour)");
            requestPermissions(new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1000);
        } else {
            initializeLogic(_savedInstanceState);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Log.i(TAG, "onRequestPermissionsResult code=" + requestCode);
        for (int i = 0; i < permissions.length; i++) {
            Log.i(TAG, "  " + permissions[i] + " -> "
                    + (grantResults[i] == PackageManager.PERMISSION_GRANTED ? "GRANTED" : "DENIED"));
        }
        if (requestCode == 1000) {
            initializeLogic(null);
        }
    }

    private void initializeLogic(Bundle savedInstanceState) {
        Log.i(TAG, "initializeLogic (camera granted = "
                + (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) + ")");
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            takePicture();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.i(TAG, "onActivityResult code=" + requestCode + " result=" + resultCode
                + " hasData=" + (data != null) + " hasExtra=" + (data != null && data.getExtras() != null));
        if (data != null && data.getExtras() != null && data.getExtras().get("data") != null) {
            Object bitmap = data.getExtras().get("data");
            Log.i(TAG, "captured image: " + bitmap.getClass().getName());
        }
    }

    private void takePicture() {
        Log.i(TAG, "takePicture: launching ACTION_IMAGE_CAPTURE");
        try {
            startActivityForResult(new Intent(MediaStore.ACTION_IMAGE_CAPTURE), 101);
        } catch (Throwable t) {
            Log.e(TAG, "takePicture failed", t);
        }
    }
}
