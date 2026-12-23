package a.a.a;

import com.besome.sketch.beans.ProjectFileBean;
import com.besome.sketch.beans.ViewBean;

import java.util.ArrayList;
import java.util.List;

/**
 * Adds one of the ready-made screens to a project that is not open in the editor.
 *
 * <p>It runs from the projects list on purpose: with no project open there is no stale in-memory
 * copy of the project that could be written back over the new screen. It refuses to touch a
 * project that still has unsaved changes, because merging a screen into a half-saved project is
 * exactly how a project gets corrupted.
 *
 * <p>Nothing existing is modified: a new screen name and a new design key are added, and every
 * other screen keeps its own key and components.
 */
public class ReadyScreens {

    /** Screen name used inside the project, and the Arabic name shown to the person. */
    public static final String[] NAMES = {"login", "list", "dashboard"};
    public static final String[] LABELS = {"تسجيل الدخول", "قائمة", "لوحة التحكم"};

    /** Returns true when the project has changes that are not on disk yet. */
    public static boolean hasUnsavedChanges(String scId) {
        try {
            return jC.b(scId).g() || jC.a(scId).d() || jC.a(scId).c() || jC.c(scId).g() || jC.d(scId).q();
        } catch (Throwable t) {
            // If the state cannot be read, treat it as dirty and do nothing.
            return true;
        }
    }

    public static boolean alreadyHas(String scId, String screenName) {
        try {
            return jC.b(scId).b(screenName + ".xml") != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Adds the screen and saves it. Returns null when it worked, or a short Arabic message
     * explaining why it did not.
     */
    public static String add(String scId, int which) {
        if (which < 0 || which >= NAMES.length) return "الشاشة غير معروفة.";
        String screenName = NAMES[which];
        // Load the project's managers before asking whether it has unsaved changes. Asking first
        // creates them empty, and an empty manager reports changes that do not exist, which made
        // this refuse a project that was never even opened.
        try {
            jC.a(scId);
            jC.b(scId);
            jC.c(scId);
            jC.d(scId);
        } catch (Throwable ignored) {
        }
        if (hasUnsavedChanges(scId)) {
            return "افتح المشروع واحفظه الأول، وبعدها ضيف الشاشة.";
        }
        if (alreadyHas(scId, screenName)) {
            return "الشاشة «" + LABELS[which] + "» موجودة في المشروع بالفعل.";
        }
        try {
            ProjectFileBean file = new ProjectFileBean(0, screenName);
            jC.b(scId).a(file);
            jC.b(scId).h();

            List<ViewBean> beans = beansFor(which);
            for (int i = 0; i < beans.size(); i++) {
                ViewBean bean = beans.get(i);
                bean.index = i;
                bean.parent = "root";
                bean.parentType = 0;
                jC.a(scId).a(file, bean);
            }
            jC.a(scId).h();
            return null;
        } catch (Throwable t) {
            return "حصل خطأ وأنا بضيف الشاشة، والمشروع ما اتغيرش.";
        }
    }

    private static List<ViewBean> beansFor(int which) {
        List<ViewBean> beans = new ArrayList<>();
        switch (which) {
            case 0 -> {
                beans.add(widget("textview1", 4, "تسجيل الدخول", 24));
                beans.add(widget("edittext1", 5, "", 16));
                beans.add(widget("edittext2", 5, "", 16));
                beans.add(widget("button1", 3, "دخول", 18));
            }
            case 1 -> {
                beans.add(widget("textview1", 4, "العناصر", 22));
                ViewBean list = widget("listview1", 9, "", 16);
                list.layout.height = -1;
                beans.add(list);
            }
            default -> {
                beans.add(widget("textview1", 4, "لوحة التحكم", 24));
                beans.add(widget("button1", 3, "الحساب", 18));
                beans.add(widget("button2", 3, "الطلبات", 18));
                beans.add(widget("button3", 3, "الإعدادات", 18));
            }
        }
        return beans;
    }

    private static ViewBean widget(String id, int type, String text, int textSize) {
        ViewBean bean = new ViewBean(id, type);
        bean.text.text = text;
        bean.text.textSize = textSize;
        bean.text.textColor = -16777216;
        bean.text.textFont = "default_font";
        bean.layout.width = -1;
        bean.layout.height = -2;
        bean.layout.marginLeft = 16;
        bean.layout.marginRight = 16;
        bean.layout.marginTop = 8;
        bean.layout.marginBottom = 8;
        bean.layout.backgroundColor = 16777215;
        return bean;
    }
}
