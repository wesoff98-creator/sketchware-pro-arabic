package pro.sketchware.blocksample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import a.a.a.Rs;

/**
 * Debug-only screen that shows one block view with an Arabic spec twice: once inside a container
 * laid out left to right, once inside one laid out right to left. The editor canvas inherits the
 * app's direction, which is right to left in Arabic, so the second one is how a placed block
 * really renders. Never part of a release build.
 */
public class BlockSampleActivity extends AppCompatActivity {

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
        root.addView(blockIn(View.LAYOUT_DIRECTION_LTR, false));

        root.addView(label("داخل حاوية RTL بدون تثبيت الاتجاه (الوضع القديم):"));
        root.addView(blockIn(View.LAYOUT_DIRECTION_RTL, false));

        root.addView(label("داخل حاوية RTL مع تثبيت اتجاه البلوك (شاشة التحرير بعد الإصلاح):"));
        root.addView(blockIn(View.LAYOUT_DIRECTION_RTL, true));

        root.addView(label("نفس البلوك مع عكس اتجاه العرض (اقتراح للقراءة العربية):"));
        root.addView(blockMirrored());

        root.addView(label("نفس البلوك: قياس LTR ثم اتجاه RTL بعرض ثابت (اقتراح ٢):"));
        root.addView(blockMeasuredThenRtl());

        root.addView(label("نفس البلوك مع ترتيب الكلمات من اليمين (اقتراح ٣):"));
        root.addView(blockChildrenReversed());

        root.addView(label("نفس البلوك مع عكس مواضع الكلمات بعد الرسم (اقتراح ٤):"));
        root.addView(blockMirroredPositions());

        root.addView(label("نفس البلوك بنص معكوس ترتيب كلماته (اقتراح ٥):"));
        root.addView(blockReversedSpec());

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

    private ViewGroup blockMirrored() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        container.setPadding(8, 8, 8, 8);
        Rs block = new Rs(this, -1, SPEC, " ", "", "securitySha256File");
        block.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        mirror(block, true);
        container.addView(block, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return container;
    }

    /**
     * Measures the block while it is laid out left to right, so it gets its full natural width,
     * then switches it to right to left and pins that measured size. If the words move to the
     * right without collapsing, this is the fix for the Arabic word order.
     */
    private ViewGroup blockMeasuredThenRtl() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        container.setPadding(8, 8, 8, 8);
        Rs block = new Rs(this, -1, SPEC, " ", "", "securitySha256File");
        block.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        int spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        block.measure(spec, spec);
        int width = block.getMeasuredWidth();
        int height = block.getMeasuredHeight();
        block.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        container.addView(block, new LinearLayout.LayoutParams(width, height));
        return container;
    }

    /** Builds the same block from a spec whose words are written in reverse order. */
    private ViewGroup blockReversedSpec() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        container.setPadding(8, 8, 8, 8);
        String[] words = SPEC.split(" ");
        StringBuilder reversed = new StringBuilder();
        for (int i = words.length - 1; i >= 0; i--) {
            reversed.append(words[i]);
            if (i > 0) reversed.append(' ');
        }
        Rs block = new Rs(this, -1, reversed.toString(), " ", "", "securitySha256File");
        block.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        container.addView(block, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return container;
    }

    /**
     * Leaves every word untouched and only moves each child to the mirrored position inside its
     * parent after each layout, so the words read right to left without being flipped themselves.
     */
    private ViewGroup blockMirroredPositions() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        container.setPadding(8, 8, 8, 8);
        Rs block = new Rs(this, -1, SPEC, " ", "", "securitySha256File");
        block.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        block.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> mirrorPositions((ViewGroup) v));
        container.addView(block, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return container;
    }

    private void mirrorPositions(ViewGroup group) {
        int width = group.getWidth();
        if (width == 0) {
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            float center = child.getLeft() + child.getWidth() / 2f;
            child.setTranslationX(width - 2f * center);
            if (child instanceof ViewGroup nested) {
                mirrorPositions(nested);
            }
        }
    }

    /**
     * Keeps every word and field as it is, but adds the block's children in reverse order, so the
     * first word of the spec ends up on the right where an Arabic reader starts.
     */
    private ViewGroup blockChildrenReversed() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        container.setPadding(8, 8, 8, 8);
        Rs block = new Rs(this, -1, SPEC, " ", "", "securitySha256File");
        block.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        reverseChildren(block);
        container.addView(block, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return container;
    }

    private void reverseChildren(ViewGroup group) {
        java.util.ArrayList<View> children = new java.util.ArrayList<>();
        for (int i = 0; i < group.getChildCount(); i++) {
            children.add(group.getChildAt(i));
        }
        group.removeAllViews();
        for (int i = children.size() - 1; i >= 0; i--) {
            group.addView(children.get(i));
        }
    }

    /** Flips the whole block horizontally, and flips every text leaf back so the words stay readable. */
    private void mirror(View view, boolean flip) {
        view.setScaleX(flip ? -1f : 1f);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child instanceof ViewGroup) {
                    mirror(child, !flip);
                } else {
                    child.setScaleX(flip ? -1f : 1f);
                }
            }
        }
    }

    private ViewGroup blockIn(int direction, boolean pinBlockLtr) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutDirection(direction);
        container.setPadding(8, 8, 8, 8);

        Rs block = new Rs(this, -1, SPEC, " ", "", "securitySha256File");
        if (pinBlockLtr) {
            block.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        }
        container.addView(block, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return container;
    }
}
