package com.besome.sketch.editor.logic;

import static pro.sketchware.utility.ThemeUtils.getColor;
import static pro.sketchware.utility.ThemeUtils.isDarkThemeEnabled;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;

import a.a.a.Rs;
import a.a.a.Ts;
import a.a.a.wB;
import pro.sketchware.R;
import pro.sketchware.databinding.PaletteBlockBinding;

public class PaletteBlock extends LinearLayout {

    public float f = 0.0F;
    private PaletteBlockBinding binding;
    private Context context;

    public PaletteBlock(Context context) {
        super(context);
        initialize(context);
    }

    public PaletteBlock(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize(context);
    }

    private void initialize(Context context) {
        this.context = context;
        binding = PaletteBlockBinding.inflate(LayoutInflater.from(context), this, true);
        f = wB.a(context, 1.0F);
        // Wide blocks used to spill over the category column instead of scrolling inside their own area.
        binding.scrollHorizontal.setClipChildren(true);
        binding.scrollHorizontal.setClipToPadding(true);
        binding.scroll.setClipChildren(true);
        binding.scroll.setClipToPadding(true);
        // The palette container stays LTR so its two columns keep their geometry. Each block
        // preview is flipped individually instead: every word of a block spec is its own view,
        // so an LTR preview puts the words of an Arabic spec in reverse order.
    }

    public Ts a(String var1, String var2, String var3) {
        View view = new View(context);
        view.setLayoutParams(getLayoutParams(8.0F));
        binding.blockBuilder.addView(view);
        Rs blockView = new Rs(context, -1, var1, var2, var3);
        blockView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        blockView.setContentDescription(arabicDescription(var3));
        blockView.setBlockType(1);
        binding.blockBuilder.addView(blockView);
        addHelp(var3);
        return blockView;
    }

    public Ts a(String var1, String var2, String var3, String var4) {
        View view = new View(context);
        view.setLayoutParams(getLayoutParams(8.0F));
        binding.blockBuilder.addView(view);
        Rs blockView = new Rs(context, -1, var1, var2, var3, var4);
        blockView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        blockView.setContentDescription(arabicDescription(var4));
        blockView.setBlockType(1);
        binding.blockBuilder.addView(blockView);
        addHelp(var4);
        return blockView;
    }

    public TextView a(String title) {
        var textView = new TextView(context);
        textView.setText(title);
        textView.setTextSize(10.0F);
        textView.setTypeface(null, Typeface.BOLD);
        textView.setGravity(Gravity.CENTER);
        textView.setPadding((int) (f * 8.0F), 0, (int) (f * 8.0F), 0);

        var cardView = new MaterialCardView(context);
        var params = getLayoutParams(30.0F);
        params.setMargins(0, 0, (int) (f * 4), (int) (f * 6));
        cardView.setLayoutParams(params);
        cardView.setCardBackgroundColor(getColor(context, isDarkThemeEnabled(context) ? R.attr.colorSurfaceContainerHigh : R.attr.colorSurfaceContainerHighest));
        cardView.addView(textView);

        binding.actionsContainer.addView(cardView);
        return textView;
    }

    public void a() {
        binding.blockBuilder.removeAllViews();
        binding.actionsContainer.removeAllViews();
    }

    public void a(String title, int color) {
        var cardView = new MaterialCardView(context);
        var params = getLayoutParams(18.0F);
        params.topMargin = (int) (f * 16.0F);
        cardView.setLayoutParams(params);
        cardView.setCardBackgroundColor(color);
        cardView.setRadius(f * 8f);

        TextView textView = new TextView(context);
        textView.setText(title);
        textView.setTextColor(getColor(context, isDarkThemeEnabled(context) ? R.attr.colorOnSurface : R.attr.colorOnSurfaceInverse));
        textView.setTextSize(10.0F);
        textView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        textView.setGravity(Gravity.CENTER | Gravity.START);
        textView.setPadding((int) (f * 12.0F), 0, (int) (f * 12.0F), 0);
        cardView.addView(textView);

        binding.blockBuilder.addView(cardView);
    }

    public void addDeprecatedBlock(String message, String type, String opCode) {
        if (message != null && !message.isEmpty()) {
            a(message, getColor(context, isDarkThemeEnabled(context) ? R.attr.colorSurfaceContainerHigh : R.attr.colorSurfaceInverse));
        }
        Ts blockView = a("", type, opCode);
        blockView.e = 0xFFBDBDBD;
        blockView.setTag(opCode);
    }

    /**
     * Shows the Arabic one-line explanation of a block right under it in the palette, so a
     * beginner can tell what a block does before dragging it. Blocks without an entry in
     * {@code assets/block_help_ar.json} get no caption.
     */
    private void addHelp(String opCode) {
        String help = BlockHelpAr.forOpCode(context, opCode);
        if (help == null) {
            return;
        }
        TextView caption = new TextView(context);
        caption.setText(help);
        caption.setTextSize(9.0F);
        caption.setTextColor(getColor(context, R.attr.colorOnSurfaceVariant));
        caption.setGravity(Gravity.END);
        caption.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        caption.setPadding((int) (f * 6.0F), 0, (int) (f * 6.0F), 0);
        binding.blockBuilder.addView(caption);

        String example = BlockHelpAr.exampleFor(context, opCode);
        if (example != null) {
            TextView exampleView = new TextView(context);
            exampleView.setText(example);
            exampleView.setTextSize(9.0F);
            exampleView.setTextColor(getColor(context, R.attr.colorPrimary));
            exampleView.setGravity(Gravity.END);
            exampleView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
            exampleView.setPadding((int) (f * 6.0F), 0, (int) (f * 6.0F), (int) (f * 6.0F));
            binding.blockBuilder.addView(exampleView);
        }
    }

    /**
     * Screen readers used to get the raw op-code turned into words ("security Sha256 File").
     * Prefer the Arabic explanation so the palette speaks Arabic like the rest of the app.
     */
    private String arabicDescription(String opCode) {
        String help = BlockHelpAr.forOpCode(context, opCode);
        return help != null ? help : generateContentDescription(opCode);
    }

    private String generateContentDescription(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        result.append(name.charAt(0));
        for (int i = 1; i < name.length(); i++) {
            char currentChar = name.charAt(i);
            if (Character.isUpperCase(currentChar)) {
                // Check if previous char is not already a space (for acronyms like "HTTPExample")
                // and if the current char is not part of an acronym (e.g. the TTP in HTTP)
                // For simplicity here, just add a space before any uppercase unless it's followed by lowercase.
                if (i + 1 < name.length() && Character.isLowerCase(name.charAt(i + 1)) || Character.isLowerCase(name.charAt(i - 1))) {
                    result.append(' ');
                }
            }
            result.append(currentChar);
        }
        return result.toString();
    }

    private LinearLayout.LayoutParams getLayoutParams(float heightMultiplier) {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int) (f * heightMultiplier));
    }

    public void setDragEnabled(boolean dragEnabled) {
        if (dragEnabled) {
            binding.scroll.b();
            binding.scrollHorizontal.b();
        } else {
            binding.scroll.a();
            binding.scrollHorizontal.a();
        }
    }

    public void setMinWidth(int minWidth) {
        binding.scroll.setMinimumWidth(minWidth - (int) (f * 5.0F));
        binding.scrollHorizontal.setMinimumWidth(minWidth - (int) (f * 5.0F));
        getLayoutParams().width = minWidth;
    }

    public void setUseScroll(boolean useScroll) {
        binding.scroll.setUseScroll(useScroll);
        binding.scrollHorizontal.setUseScroll(useScroll);
    }
}
