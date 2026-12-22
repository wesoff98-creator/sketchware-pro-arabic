package com.sample.block;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import a.a.a.Rs;

/**
 * Shows one block view with an Arabic spec twice: once inside a container laid out left to right,
 * once inside a container laid out right to left. The editor canvas inherits the app's direction,
 * which is right to left in Arabic, so the second one is how a placed block really renders.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "BlockSample";
    private static final String SPEC =
            "الأمن: احسب SHA-256 للملف %s وخزّنه في المتغير %m.varStr";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(24, 72, 24, 24);

        root.addView(label("داخل حاوية LTR (زي شريط البلوكات):"));
        root.addView(blockIn(View.LAYOUT_DIRECTION_LTR, "ltr"));

        root.addView(label("داخل حاوية RTL (زي شاشة التحرير في تطبيق عربي):"));
        root.addView(blockIn(View.LAYOUT_DIRECTION_RTL, "rtl"));

        setContentView(root);
    }

    private TextView label(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(15);
        view.setTextColor(Color.BLACK);
        view.setGravity(Gravity.START);
        view.setPadding(0, 32, 0, 12);
        return view;
    }

    private ViewGroup blockIn(int direction, String tag) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutDirection(direction);
        container.setPadding(8, 8, 8, 8);

        Rs block = new Rs(this, -1, SPEC, " ", "", "securitySha256File");
        block.setTag(tag);
        container.addView(block, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        Log.i(TAG, "built block in " + tag + " container");
        return container;
    }
}
