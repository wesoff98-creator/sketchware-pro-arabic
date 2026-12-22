package com.besome.sketch.editor.logic;

import android.view.View;
import android.view.ViewGroup;

/**
 * Mirrors the contents of a block view so its words read right to left.
 *
 * <p>A block view lays the words of its spec out from the left edge with absolute positions, so an
 * Arabic spec reads backwards. The block class is not ours to change, but its children can be moved
 * after layout: every child is placed where the mirrored position would be. Touch, focus and the
 * input fields keep working because the views themselves are moved, not copied.
 */
public final class RtlBlockMirror {

    private RtlBlockMirror() {
    }

    public static void apply(View block) {
        if (!(block instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) block;
        group.addOnLayoutChangeListener((v, left, top, right, bottom,
                                         oldLeft, oldTop, oldRight, oldBottom) -> mirror(group));
        group.post(() -> mirror(group));
    }

    private static void mirror(ViewGroup group) {
        int width = group.getWidth();
        if (width <= 0) {
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.GONE) {
                continue;
            }
            // Left/right below are layout positions, so this stays correct however often it runs.
            float targetLeft = width - child.getRight();
            child.setTranslationX(targetLeft - child.getLeft());
        }
    }
}
