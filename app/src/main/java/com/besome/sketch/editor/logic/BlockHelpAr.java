package com.besome.sketch.editor.logic;

import android.content.Context;
import android.content.res.AssetManager;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;

/**
 * Arabic one-line explanations for the blocks shown in the logic editor palette.
 *
 * <p>The text lives in {@code assets/block_help_ar.json}, keyed by block op-code, so the
 * explanations can be extended without touching code. A block with no entry simply shows
 * no caption.
 */
public final class BlockHelpAr {

    private static final String ASSET = "block_help_ar.json";
    private static final String EXAMPLES_ASSET = "block_examples_ar.json";
    private static HashMap<String, String> cache;
    private static HashMap<String, String> exampleCache;

    private BlockHelpAr() {
    }

    public static String forOpCode(Context context, String opCode) {
        if (opCode == null || opCode.isEmpty()) {
            return null;
        }
        HashMap<String, String> table = table(context);
        String help = table.get(opCode);
        return help == null || help.isEmpty() ? null : help;
    }

    /**
     * A short, ready-to-follow example of the block in use, or null when none is written yet.
     */
    public static String exampleFor(Context context, String opCode) {
        if (opCode == null || opCode.isEmpty()) {
            return null;
        }
        if (exampleCache == null) {
            exampleCache = load(context, EXAMPLES_ASSET);
        }
        String example = exampleCache.get(opCode);
        return example == null || example.isEmpty() ? null : example;
    }

    private static HashMap<String, String> table(Context context) {
        if (cache != null) {
            return cache;
        }
        cache = load(context, ASSET);
        return cache;
    }

    private static HashMap<String, String> load(Context context, String assetName) {
        HashMap<String, String> loaded = new HashMap<>();
        AssetManager assets = context.getApplicationContext().getAssets();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(assets.open(assetName), "UTF-8"))) {
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
            JSONObject object = new JSONObject(builder.toString());
            for (java.util.Iterator<String> it = object.keys(); it.hasNext(); ) {
                String key = it.next();
                loaded.put(key, object.optString(key, ""));
            }
        } catch (Exception ignored) {
            // A missing or broken asset just means no captions; the palette still works.
        }
        return loaded;
    }
}
