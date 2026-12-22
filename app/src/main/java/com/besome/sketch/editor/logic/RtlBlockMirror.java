package com.besome.sketch.editor.logic;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

/**
 * Mirrors the contents of a block view so its words read right to left.
 *
 * <p>A block view places the words of its spec from the left edge with absolute positions, so an
 * Arabic spec reads backwards. The block class is not ours to change, but its children can be moved
 * once layout has finished: every child is put where the mirrored position would be. The views
 * themselves are moved, not copied, so touch and the input fields keep working.
 *
 * <p>Timing matters: the block positions its children in a later layout pass, so mirroring has to
 * wait for the whole tree to be laid out. Doing it too early finds every child at the left edge and
 * stacks them all on top of each other.
 */
public final class RtlBlockMirror {

    private RtlBlockMirror() {
    }

    public static void apply(View block) {
        if (!(block instanceof ViewGroup group)) {
            return;
        }
        ViewTreeObserver observer = group.getViewTreeObserver();
        observer.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (!mirror(group)) {
                    // Children were not positioned yet; try once more after the next pass.
                    group.post(() -> mirror(group));
                }
            }
        });
        group.addOnLayoutChangeListener((v, left, top, right, bottom,
                                         oldLeft, oldTop, oldRight, oldBottom) -> group.post(() -> mirror(group)));
    }

    private static boolean mirror(ViewGroup group) {
        int width = group.getWidth();
        int count = group.getChildCount();
        if (width <= 0 || count == 0) {
            return false;
        }
        // If every child sits at the same left edge the block has not positioned them yet.
        int firstLeft = group.getChildAt(0).getLeft();
        boolean positioned = false;
        for (int i = 1; i < count; i++) {
            if (group.getChildAt(i).getLeft() != firstLeft) {
                positioned = true;
                break;
            }
        }
        if (!positioned && count > 1) {
            return false;
        }
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.GONE) {
                continue;
            }
            float targetLeft = width - child.getRight();
            child.setTranslationX(targetLeft - child.getLeft());
        }
        return true;
    }
}
