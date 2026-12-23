package a.a.a;

import android.content.Context;
import android.content.res.AssetManager;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Creates a brand-new project that already contains one of the ready-made screens, plus the main
 * screen. It writes the project files directly, once, before the project has ever existed in the
 * app - so there is no in-memory copy that could be written back over it. That is the whole reason
 * this is a "new project" action and not an "add to my project" action.
 */
public class ReadyProject {

    private static final String KEY = "sketchwaresecure";

    /** The three ready-made screens, with the components each one starts with. */
    private static final String[][] SCREEN_NAMES = {
            {"login", "تسجيل الدخول"},
            {"list", "قائمة"},
            {"dashboard", "لوحة التحكم"},
    };

    public static String[] labels() {
        String[] out = new String[SCREEN_NAMES.length];
        for (int i = 0; i < SCREEN_NAMES.length; i++) out[i] = SCREEN_NAMES[i][1];
        return out;
    }

    /** Returns null on success, or an Arabic message explaining why it did not work. */
    public static String create(Context context, String projectName, int which) {
        if (which < 0 || which >= SCREEN_NAMES.length) return "الشاشة غير معروفة.";
        String screen = SCREEN_NAMES[which][0];
        String label = SCREEN_NAMES[which][1];
        try {
            File root = new File(android.os.Environment.getExternalStorageDirectory(), ".sketchware");
            String scId = nextProjectId(root);
            String packageName = "com.my.app" + scId;

            writeEnc(new File(root, "mysc/list/" + scId + "/project"), projectJson(scId, projectName, packageName));
            writeEnc(new File(root, "data/" + scId + "/file"), screenList(screen));
            writeEnc(new File(root, "bak/" + scId + "/file"), screenList(screen));
            writeEnc(new File(root, "data/" + scId + "/view"), design(screen));
            writeEnc(new File(root, "bak/" + scId + "/view"), design(screen));
            writeEnc(new File(root, "data/" + scId + "/logic"), "");
            writeEnc(new File(root, "bak/" + scId + "/logic"), "");
            writePlain(new File(root, "data/" + scId + "/project_config"), "{\"enable_viewbinding\":\"false\",\"xml_command\":\"true\"}");
            writePlain(new File(root, "data/" + scId + "/permission"), "");

            File icon = new File(root, "resources/icons/" + scId + "/icon.png");
            icon.getParentFile().mkdirs();
            if (!copyDefaultIcon(context.getAssets(), icon)) {
                return "مقدرتش أجهز أيقونة المشروع.";
            }
            return null;
        } catch (Throwable t) {
            return "حصل خطأ وأنا بعمل المشروع، والمشروع ما اتخلقش. (" + label + ")";
        }
    }

    private static String nextProjectId(File root) {
        int max = 600;
        File[] dirs = new File(root, "mysc/list").listFiles();
        if (dirs != null) {
            for (File dir : dirs) {
                try {
                    max = Math.max(max, Integer.parseInt(dir.getName()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.valueOf(max + 1);
    }

    private static String projectJson(String scId, String name, String packageName) throws Exception {
        JSONObject o = new JSONObject();
        o.put("custom_icon", true);
        o.put("sc_ver_code", "1");
        o.put("my_ws_name", name);
        o.put("color_accent", -10455380);
        o.put("my_app_name", name);
        o.put("sc_ver_name", "1.0");
        o.put("sc_id", scId);
        o.put("color_primary", -10455380);
        o.put("color_control_highlight", -2497793);
        o.put("color_control_normal", -10455380);
        o.put("my_sc_reg_dt", "20261223220000");
        o.put("sketchware_ver", 151);
        o.put("isIconAdaptive", false);
        o.put("my_sc_pkg_name", packageName);
        o.put("color_primary_dark", -10455380);
        return o.toString();
    }

    private static String screenList(String screen) throws Exception {
        StringBuilder sb = new StringBuilder("@activity\n");
        for (String name : new String[]{"main", screen}) {
            JSONObject f = new JSONObject();
            f.put("fileName", name);
            f.put("fileType", 0);
            f.put("keyboardSetting", 0);
            f.put("options", 1);
            f.put("orientation", 0);
            f.put("theme", -1);
            sb.append(f).append("\n");
        }
        sb.append("@customview\n");
        return sb.toString();
    }

    /**
     * One "@main.xml" section then one "@<screen>.xml" section. The main section carries no
     * components, so the new project's main screen is byte-for-byte what a fresh project has; the
     * ready screen lives beside it and nothing is added to main.
     */
    private static String design(String screen) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("@main.xml\n");
        sb.append("@").append(screen).append(".xml\n");
        int i = 0;
        for (String[] c : componentsFor(screen)) {
            sb.append(component(c[0], Integer.parseInt(c[1]), i++, c[2], Integer.parseInt(c[3]))).append("\n");
        }
        return sb.toString();
    }

    private static String[][] componentsFor(String screen) {
        switch (screen) {
            case "login":
                return new String[][]{
                        {"textview1", "4", "تسجيل الدخول", "24"},
                        {"edittext1", "5", "", "16"},
                        {"edittext2", "5", "", "16"},
                        {"button1", "3", "دخول", "18"}};
            case "list":
                return new String[][]{
                        {"textview1", "4", "العناصر", "22"},
                        {"listview1", "9", "", "16"}};
            default:
                return new String[][]{
                        {"textview1", "4", "لوحة التحكم", "24"},
                        {"button1", "3", "الحساب", "18"},
                        {"button2", "3", "الطلبات", "18"},
                        {"button3", "3", "الإعدادات", "18"}};
        }
    }

    private static String component(String id, int type, int index, String text, int textSize) throws Exception {
        JSONObject o = new JSONObject();
        o.put("adSize", "");
        o.put("adUnitId", "");
        o.put("alpha", 1.0);
        o.put("checked", 0);
        o.put("choiceMode", 0);
        o.put("clickable", 1);
        o.put("convert", "");
        o.put("customView", "");
        o.put("dividerHeight", 1);
        o.put("enabled", 1);
        o.put("firstDayOfWeek", 1);
        o.put("id", id);
        JSONObject image = new JSONObject();
        image.put("rotate", 0);
        image.put("scaleType", "CENTER");
        o.put("image", image);
        o.put("indeterminate", "false");
        o.put("index", index);
        o.put("inject", "");
        JSONObject layout = new JSONObject();
        layout.put("backgroundColor", 16777215);
        layout.put("borderColor", -16740915);
        layout.put("gravity", 0);
        layout.put("height", type == 9 ? -1 : -2);
        layout.put("layoutGravity", 0);
        layout.put("marginBottom", 8);
        layout.put("marginLeft", 16);
        layout.put("marginRight", 16);
        layout.put("marginTop", 8);
        layout.put("orientation", -1);
        layout.put("paddingBottom", 0);
        layout.put("paddingLeft", 0);
        layout.put("paddingRight", 0);
        layout.put("paddingTop", 0);
        layout.put("weight", 0);
        layout.put("weightSum", 0);
        layout.put("width", -1);
        o.put("layout", layout);
        o.put("max", 100);
        o.put("parent", "root");
        o.put("parentAttributes", new JSONObject());
        o.put("parentType", 0);
        o.put("preIndex", 0);
        o.put("preParentType", 0);
        o.put("progress", 0);
        o.put("progressStyle", "?android:progressBarStyle");
        o.put("scaleX", 1.0);
        o.put("scaleY", 1.0);
        o.put("spinnerMode", 1);
        JSONObject t = new JSONObject();
        t.put("hint", "");
        t.put("hintColor", 16777215);
        t.put("imeOption", 0);
        t.put("inputType", 1);
        t.put("line", 0);
        t.put("singleLine", 0);
        t.put("text", text);
        t.put("textColor", -16777216);
        t.put("textFont", "default_font");
        t.put("textSize", textSize);
        t.put("textType", 0);
        o.put("text", t);
        o.put("translationX", 0.0);
        o.put("translationY", 0.0);
        o.put("type", type);
        return o.toString();
    }

    private static boolean copyDefaultIcon(AssetManager assets, File target) {
        // The app ships its default launcher icon inside the resource bundle it extracts for a new
        // project; take mipmap-xhdpi/ic_launcher.png from there.
        try (ZipInputStream zip = new ZipInputStream(assets.open("resource/600/res.zip"))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (!entry.getName().endsWith("mipmap-xhdpi/ic_launcher.png")) continue;
                try (FileOutputStream out = new FileOutputStream(target)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = zip.read(buffer)) > 0) out.write(buffer, 0, read);
                }
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void writeEnc(File file, String text) throws Exception {
        file.getParentFile().mkdirs();
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE,
                new SecretKeySpec(KEY.getBytes("UTF-8"), "AES"),
                new IvParameterSpec(KEY.getBytes("UTF-8")));
        byte[] encrypted = cipher.doFinal(text.getBytes("UTF-8"));
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(encrypted);
        }
    }

    private static void writePlain(File file, String text) throws Exception {
        file.getParentFile().mkdirs();
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(text.getBytes("UTF-8"));
        }
    }
}
