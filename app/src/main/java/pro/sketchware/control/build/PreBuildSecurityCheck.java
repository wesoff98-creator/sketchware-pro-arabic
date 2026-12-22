package pro.sketchware.control.build;

import android.app.Activity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import a.a.a.jC;
import com.besome.sketch.beans.BlockBean;
import com.besome.sketch.beans.ProjectFileBean;
import mod.hey.studios.build.BuildSettings;
import pro.sketchware.R;

/**
 * Optional pre-build security check.
 *
 * <p>It reads what the build will actually write into the manifest, lists the findings in Arabic
 * with a suggested fix for each, and then lets the user build anyway. It never blocks a build and
 * never changes a project on its own.
 */
public final class PreBuildSecurityCheck {

    private PreBuildSecurityCheck() {
    }

    /**
     * Shows the findings, then runs {@code onProceed} whether the list is empty or the user chose
     * to continue. The build is only skipped when the user cancels.
     */
    public static void confirmIfNeeded(Activity activity, String scId, Runnable onProceed) {
        List<String> findings = collect(scId);
        if (findings.isEmpty()) {
            onProceed.run();
            return;
        }

        StringBuilder message = new StringBuilder();
        for (String finding : findings) {
            message.append("• ").append(finding).append("\n\n");
        }
        message.append(activity.getString(R.string.security_check_optional_note));

        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.security_check_title)
                .setMessage(message.toString().trim())
                .setPositiveButton(R.string.security_check_build_anyway, (dialog, which) -> onProceed.run())
                .setNegativeButton(R.string.common_word_cancel, null)
                .show();
    }

    /**
     * @return One Arabic sentence per finding, each carrying its suggested fix.
     */
    public static List<String> collect(String scId) {
        List<String> findings = new ArrayList<>();

        findings.add("النسخ الاحتياطي مفعّل (allowBackup=true) في كل تطبيق بيتولّد: أي حد يقدر يسحب بيانات التطبيق بنسخة احتياطية. الحل: اقفله من إعدادات المشروع لو التطبيق مش محتاجه.");

        try {
            BuildSettings buildSettings = new BuildSettings(scId);
            boolean cleartext = !buildSettings
                    .getValue(BuildSettings.SETTING_NO_HTTP_LEGACY, BuildSettings.SETTING_GENERIC_VALUE_FALSE)
                    .equals(BuildSettings.SETTING_GENERIC_VALUE_TRUE);
            if (cleartext) {
                findings.add("التطبيق بيسمح باتصالات HTTP غير مشفّرة (usesCleartextTraffic=true): أي حد على نفس الشبكة يقدر يقرا اللي بيتبعت. الحل: فعّل «منع HTTP القديم» من إعدادات البناء.");
            }
        } catch (Exception ignored) {
        }

        findings.addAll(permissionFindings(scId));
        return findings;
    }

    private static List<String> permissionFindings(String scId) {
        List<String> found = new ArrayList<>();
        boolean camera = false;
        boolean sms = false;
        boolean audio = false;
        boolean fineLocation = false;
        boolean storage = false;

        try {
            for (ProjectFileBean file : jC.b(scId).b()) {
                for (ArrayList<BlockBean> blocks : jC.a(scId).b(file.getJavaName()).values()) {
                    for (BlockBean block : blocks) {
                        if (!"addPermission".equals(block.opCode) || block.parameters.isEmpty()) {
                            continue;
                        }
                        String permission = block.parameters.get(0);
                        if (permission.contains("CAMERA")) camera = true;
                        if (permission.contains("SMS")) sms = true;
                        if (permission.contains("RECORD_AUDIO")) audio = true;
                        if (permission.contains("ACCESS_FINE_LOCATION")) fineLocation = true;
                        if (permission.contains("EXTERNAL_STORAGE")) storage = true;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        if (sms) {
            found.add("التطبيق بيطلب إذن الرسائل SMS: ده إذن حساس جدًا وجوجل بترفضه في معظم التطبيقات. الحل: شيله لو مش محتاجه فعلاً.");
        }
        if (camera) {
            found.add("التطبيق بيطلب الكاميرا: المستخدم لازم يوافق، ولو مش بتستخدمها في مكان واضح الأفضل تشيلها.");
        }
        if (audio) {
            found.add("التطبيق بيطلب تسجيل الصوت: إذن حساس، وضح للمستخدم ليه قبل ما تطلبه.");
        }
        if (fineLocation) {
            found.add("التطبيق بيطلب الموقع الدقيق: اطلب الموقع التقريبي لو مش محتاج الدقيق، ده بيقلل الرفض.");
        }
        if (storage) {
            found.add("التطبيق بيطلب الوصول للتخزين: على أندرويد 13+ الإذن ده مش شغال، الأفضل تستخدم التخزين الخاص بالتطبيق.");
        }
        return found;
    }
}
