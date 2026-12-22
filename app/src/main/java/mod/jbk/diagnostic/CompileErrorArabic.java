package mod.jbk.diagnostic;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Explains common build errors in Arabic, in plain words, so a beginner can tell what to fix
 * without reading javac's English.
 *
 * <p>This class deliberately has no Android dependencies: it is plain Java so it can be compiled
 * and exercised on its own, and the compile log screen is the only caller.
 */
public final class CompileErrorArabic {

    private static final int MAX_EXPLANATIONS = 3;

    /**
     * Order matters: the first rules are the specific ones, the broad ones come last.
     * Each entry is {text to look for in the log, Arabic explanation}.
     */
    private static final String[][] RULES = {
            {"cannot find symbol", "فيه اسم مستخدم في البلوكات ومش موجود في المشروع، زي متغير اتغير اسمه أو اتمسح."},
            {"package r does not exist", "فيه عنصر أو صورة البلوك بيستخدمها مش موجودة في المشروع."},
            {"cannot find symbol variable r", "فيه عنصر أو صورة البلوك بيستخدمها مش موجودة في المشروع."},
            {"incompatible types", "بتحط قيمة من نوع في مكان بياخد نوع تاني، زي نص في مكان رقم."},
            {"reached end of file while parsing", "فيه قوس أو بلوك مفتوح ومش مقفول. راجع آخر بلوك ضفته."},
            {"';' expected", "ناقص فاصلة أو قوس في البلوكات. راجع آخر بلوك ضفته."},
            {"illegal start of expression", "فيه بلوك مركّب في مكان مش مسموح فيه."},
            {"duplicate class", "فيه كلاس متكرر بنفس الاسم في المشروع."},
            {"method does not override", "فيه بلوك بيعيد تعريف دالة بشكل غلط."},
            {"unreachable statement", "فيه كود بعد بلوك بيوقف التنفيذ، ومش هيتنفذ أبدًا."},
            {"no such file or directory", "فيه ملف أو مجلد البلوك بيستخدمه مش موجود."},
            {"resource not found", "فيه عنصر أو ملف مش موجود في المشروع."},
            {"aapt", "فيه مشكلة في ملفات المشروع نفسه (التصميم أو الصور أو النصوص)."},
            {"outofmemoryerror", "البناء احتاج ذاكرة أكتر من المتاح. جرّب تقفل تطبيقات تانية أو تقلل البلوكات."},
            {"permission denied", "التطبيق مش قادر يوصل لملف. راجع صلاحية التخزين."},
            {"unresolved reference", "فيه اسم مش معروف في البلوكات."},
            {"gradle", "فيه مشكلة في إعدادات البناء نفسها."},
    };

    private CompileErrorArabic() {
    }

    /**
     * @param log the raw build log, English, as the compiler printed it
     * @return Arabic explanations, most specific first, at most three, never null
     */
    public static List<String> explain(String log) {
        List<String> explanations = new ArrayList<>();
        if (log == null || log.isEmpty()) {
            return explanations;
        }
        String lower = log.toLowerCase(Locale.ROOT);
        for (String[] rule : RULES) {
            if (explanations.size() >= MAX_EXPLANATIONS) {
                break;
            }
            if (lower.contains(rule[0]) && !explanations.contains(rule[1])) {
                explanations.add(rule[1]);
            }
        }
        if (explanations.isEmpty() && (lower.contains("error") || lower.contains("failed"))) {
            explanations.add("البناء فشل. أول سطر فيه error تحت بيقول السبب، والشرح هنا بيغطي الحالات الشائعة بس.");
        }
        return explanations;
    }
}
