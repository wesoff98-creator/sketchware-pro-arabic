package pro.sketchware.blocks;

import android.content.Context;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.besome.sketch.editor.logic.BlockHelpAr;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import a.a.a.ArabicSpecOrder;
import a.a.a.xB;
import mod.hilal.saif.blocks.BlocksHandler;
import pro.sketchware.R;

/**
 * «مكتبة البلوكات»: a reference a person can open from the logic editor without leaving it. It
 * lists the palette's categories, then each block in a category with what it does in one line and
 * one example sentence. Nothing here is required to use the editor: it is a map, not a gate.
 *
 * The wording comes from the same place the palette captions come from
 * ({@code assets/block_help_ar.json} and {@code assets/block_examples_ar.json}, keyed by op-code
 * through {@link BlockHelpAr}), so a block can never read one thing under itself in the palette and
 * another thing here.
 */
public final class BlockLibrary {

    /** One category of the palette: its title, its colour, and the blocks it holds. */
    private static final class Category {
        final int titleRes;
        final int color;
        final String[] opCodes;

        Category(int titleRes, int color, String[] opCodes) {
            this.titleRes = titleRes;
            this.color = color;
            this.opCodes = opCodes;
        }
    }

    private static final String[] LOGIC = {
            "mathGetDip", "mathGetDisplayWidth", "mathGetDisplayHeight", "mathPi", "mathE", "mathPow",
            "mathMin", "mathMax", "mathSqrt", "mathAbs", "mathRound", "mathCeil", "mathFloor",
            "mathSin", "mathCos", "mathTan", "mathAsin", "mathAcos", "mathAtan", "mathExp",
            "mathLog", "mathLog10", "mathToRadian", "mathToDegree"
    };

    private static final String[] STORAGE = {
            "getAssetFile", "copyAssetFile", "fileutilread", "fileutilwrite", "fileutilcopy",
            "fileutilcopydir", "fileutilmove", "fileutildelete", "renameFile", "fileutilisexist",
            "fileutilmakedir", "fileutillistdir", "fileutilisdir", "fileutilisfile", "fileutillength",
            "fileutilStartsWith", "fileutilEndsWith", "fileutilGetLastSegmentPath",
            "getExternalStorageDir", "getPackageDataDir", "getPublicDir", "resizeBitmapFileRetainRatio",
            "resizeBitmapFileToSquare", "resizeBitmapFileToCircle", "resizeBitmapFileWithRoundedBorder",
            "cropBitmapFileFromCenter", "rotateBitmapFile", "scaleBitmapFile", "skewBitmapFile",
            "setBitmapFileColorFilter", "setBitmapFileBrightness", "setBitmapFileContrast", "getJpegRotate"
    };

    private BlockLibrary() {
    }

    private static List<Category> categories() {
        List<Category> out = new ArrayList<>();
        out.add(new Category(R.string.palette_category_ui, 0xff4a6cd4, new String[0]));
        out.add(new Category(R.string.palette_category_permissions, 0xffe1a92a, new String[0]));
        out.add(new Category(R.string.palette_category_storage, 0xffa1887f, STORAGE));
        out.add(new Category(R.string.palette_category_network, 0xff2ca5e2, new String[0]));
        out.add(new Category(R.string.palette_category_services, 0xff8a55d7, new String[0]));
        out.add(new Category(R.string.palette_category_logic, 0xffee7d16, LOGIC));
        out.add(new Category(R.string.palette_category_media, 0xff5cb722, new String[0]));
        out.add(new Category(R.string.palette_category_device, 0xffcc5b22, new String[0]));
        out.add(new Category(R.string.palette_category_time, 0xff23b9a9, new String[0]));
        out.add(new Category(R.string.palette_category_security, 0xff546e7a, new String[0]));
        return out;
    }

    /** Opens the library: a list of categories, each with the blocks it holds. */
    public static void show(Context context) {
        List<Category> all = categories();
        String[] titles = new String[all.size()];
        for (int i = 0; i < all.size(); i++) {
            Category c = all.get(i);
            String name = context.getString(c.titleRes);
            titles[i] = c.opCodes.length == 0 ? name : name + " (" + c.opCodes.length + ")";
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.block_library_title)
                .setItems(titles, (dialog, which) -> showCategory(context, all.get(which)))
                .setNegativeButton(R.string.common_word_close, null)
                .show();
    }

    private static void showCategory(Context context, Category category) {
        String categoryName = context.getString(category.titleRes);
        if (category.opCodes.length == 0) {
            new MaterialAlertDialogBuilder(context)
                    .setTitle(categoryName)
                    .setMessage(R.string.block_library_coming)
                    .setPositiveButton(R.string.common_word_close, null)
                    .show();
            return;
        }
        String[] names = new String[category.opCodes.length];
        for (int i = 0; i < category.opCodes.length; i++) {
            names[i] = blockName(context, category.opCodes[i]);
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(categoryName)
                .setItems(names, (dialog, which) -> showBlock(context, category.opCodes[which]))
                .setNegativeButton(R.string.common_word_close, null)
                .show();
    }

    private static void showBlock(Context context, String opCode) {
        String what = BlockHelpAr.forOpCode(context, opCode);
        String example = BlockHelpAr.exampleFor(context, opCode);

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (context.getResources().getDisplayMetrics().density * 20);
        column.setPadding(pad, pad / 2, pad, 0);

        TextView whatView = new TextView(context);
        whatView.setText(what == null ? context.getString(R.string.block_library_coming) : what);
        whatView.setTextSize(16.0F);
        column.addView(whatView);

        if (example != null) {
            TextView exampleView = new TextView(context);
            exampleView.setText(example);
            exampleView.setTextSize(14.0F);
            exampleView.setPadding(0, pad / 2, 0, 0);
            column.addView(exampleView);
        }

        ScrollView scroll = new ScrollView(context);
        scroll.addView(column);

        new MaterialAlertDialogBuilder(context)
                .setTitle(blockName(context, opCode))
                .setView(scroll)
                .setPositiveButton(R.string.common_word_close, null)
                .show();
    }

    /**
     * The block's own text, exactly as the palette draws it. A few blocks are not in the built-in
     * spec table at all; their text lives in the extra-blocks table the palette also draws from, so
     * that is the next place to look before falling back to the op-code.
     */
    private static String blockName(Context context, String opCode) {
        String spec = xB.allSpecs(context).get(opCode);
        if (!TextUtils.isEmpty(spec)) {
            return spec;
        }
        String extra = extraSpec(context, opCode);
        return TextUtils.isEmpty(extra) ? opCode : extra;
    }

    private static HashMap<String, String> extraSpecs;

    private static String extraSpec(Context context, String opCode) {
        if (extraSpecs == null) {
            HashMap<String, String> loaded = new HashMap<>();
            ArrayList<HashMap<String, Object>> blocks = new ArrayList<>();
            BlocksHandler.builtInBlocks(blocks);
            for (HashMap<String, Object> block : blocks) {
                Object name = block.get("name");
                Object spec = block.get("spec");
                if (name instanceof String && spec instanceof String) {
                    loaded.put((String) name, ArabicSpecOrder.display((String) name, (String) spec));
                }
            }
            extraSpecs = loaded;
        }
        return extraSpecs.get(opCode);
    }
}
