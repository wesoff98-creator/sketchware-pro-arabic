package pro.sketchware.blocks;

import android.content.Context;
import android.content.res.AssetManager;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.besome.sketch.editor.logic.BlockHelpAr;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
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
 * The categories and their blocks come from {@code assets/block_library_categories.json}, which
 * mirrors the palette, so the library cannot drift from the palette by hand. The wording comes from
 * the same place the palette captions come from ({@code assets/block_help_ar.json} and
 * {@code assets/block_examples_ar.json}), so a block can never read one thing under itself in the
 * palette and another thing here.
 */
public final class BlockLibrary {

    /** One category of the palette: its title resource name and the blocks it holds. */
    private static final class Category {
        final String titleResource;
        final String[] opCodes;

        Category(String titleResource, String[] opCodes) {
            this.titleResource = titleResource;
            this.opCodes = opCodes;
        }
    }

    private static final String CATEGORIES_ASSET = "block_library_categories.json";
    private static List<Category> cache;

    private BlockLibrary() {
    }

    private static String text(Context context, String resourceName) {
        int id = context.getResources().getIdentifier(resourceName, "string", context.getPackageName());
        return id == 0 ? resourceName : context.getString(id);
    }

    private static List<Category> categories(Context context) {
        if (cache != null) {
            return cache;
        }
        List<Category> loaded = new ArrayList<>();
        try {
            AssetManager assets = context.getApplicationContext().getAssets();
            BufferedReader reader = new BufferedReader(new InputStreamReader(assets.open(CATEGORIES_ASSET), "UTF-8"));
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
            reader.close();
            JSONArray array = new JSONArray(builder.toString());
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                JSONArray ops = item.optJSONArray("ops");
                String[] codes = new String[ops == null ? 0 : ops.length()];
                for (int j = 0; j < codes.length; j++) {
                    codes[j] = ops.optString(j);
                }
                loaded.add(new Category(item.optString("title"), codes));
            }
        } catch (Exception ignored) {
            // A missing or broken asset leaves the library empty rather than wrong.
        }
        cache = loaded;
        return cache;
    }

    /** Opens the library: a list of categories, each with how many blocks it holds. */
    public static void show(Context context) {
        List<Category> all = categories(context);
        String[] titles = new String[all.size()];
        for (int i = 0; i < all.size(); i++) {
            Category c = all.get(i);
            // Every category carries its count, so a smaller number reads as progress and not as a gap.
            titles[i] = text(context, c.titleResource) + " (" + c.opCodes.length + ")";
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.block_library_title)
                .setItems(titles, (dialog, which) -> showCategory(context, all.get(which)))
                .setNegativeButton(R.string.common_word_close, null)
                .show();
    }

    private static void showCategory(Context context, Category category) {
        String categoryName = text(context, category.titleResource);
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
            return neutraliseFields(spec);
        }
        String extra = extraSpec(opCode);
        return TextUtils.isEmpty(extra) ? opCode : neutraliseFields(extra);
    }

    /**
     * A field that has not resolved shows its key: %m.color, %m.listStr. In the library that reads
     * as a piece of code inside an Arabic sentence, so the key becomes the Arabic word for the
     * field. The block keeps its field; only the label the reader sees changes.
     */
    /**
     * The Arabic word for a field whose key has no label of its own, so the block never reads as
     * %m.something. A key not in this table is shown as the word «حقل», never as its key.
     */
    private static String fieldWord(String key) {
        switch (key) {
            case "listStr": return "\u0642\u0627\u0626\u0645\u0629";
            case "inputstream": return "\u0645\u0644\u0641 \u0645\u0641\u062a\u0648\u062d";
            case "directoryType": return "\u0646\u0648\u0639 \u0627\u0644\u0645\u062c\u0644\u062f";
            case "color": return "\u0627\u0644\u0644\u0648\u0646";
            case "drawable": return "\u0631\u0633\u0645\u0629";
            case "visible": return "\u0627\u0644\u0638\u0647\u0648\u0631";
            case "view": return "\u0627\u0644\u0639\u0646\u0635\u0631";
            case "varStr": return "\u0645\u062a\u063a\u064a\u0631 \u0646\u0635\u064a";
            case "varBool": return "\u0645\u062a\u063a\u064a\u0631 \u0645\u0646\u0637\u0642\u064a";
            case "varInt": return "\u0645\u062a\u063a\u064a\u0631 \u0631\u0642\u0645\u064a";
            default: return "\u062d\u0642\u0644";
        }
    }

    private static String neutraliseFields(String text) {
        if (text == null || text.indexOf("%m.") < 0) {
            return text;
        }
        StringBuilder out = new StringBuilder(text.length() + 16);
        int index = 0;
        while (true) {
            int start = text.indexOf("%m.", index);
            if (start < 0) {
                out.append(text, index, text.length());
                break;
            }
            int end = start + 3;
            while (end < text.length()) {
                char c = text.charAt(end);
                if (Character.isLetterOrDigit(c) || c == '_') {
                    end++;
                } else {
                    break;
                }
            }
            out.append(text, index, start);
            out.append(fieldWord(text.substring(start + 3, end)));
            index = end;
        }
        return out.toString();
    }

    private static HashMap<String, String> extraSpecs;

    private static String extraSpec(String opCode) {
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
