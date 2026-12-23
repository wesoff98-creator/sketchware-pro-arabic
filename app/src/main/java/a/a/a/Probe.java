package a.a.a;

import com.besome.sketch.beans.ProjectFileBean;
import com.besome.sketch.beans.ViewBean;

/**
 * Debug-only probe used while tracking down why a generated screen opens with an empty canvas.
 * Kept in its own class because ViewEditorFragment has a member named "a" that shadows the
 * package prefix, so the manager can not be spelled out from there.
 */
public class Probe {

    public static void logDesignOpen(String scId, ProjectFileBean projectFileBean) {
        try {
            eC manager = jC.a(scId);
            java.util.ArrayList<ViewBean> views = manager.d(projectFileBean.getXmlName());
            android.util.Log.i("PROBE", "design-open sc=" + scId
                    + " xml=" + projectFileBean.getXmlName()
                    + " java=" + projectFileBean.getJavaName()
                    + " parsed=" + (views == null ? -1 : views.size())
                    + " keys=" + (manager.c == null ? "null" : manager.c.keySet()));
            if (views != null) {
                for (ViewBean view : views) {
                    android.util.Log.i("PROBE", "  view id=" + view.id + " type=" + view.type
                            + " parent=" + view.parent + " index=" + view.index);
                }
            }
        } catch (Throwable t) {
            android.util.Log.i("PROBE", "design-open threw " + t);
        }
    }
}
