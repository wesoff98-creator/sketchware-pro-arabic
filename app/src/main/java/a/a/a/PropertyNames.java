package a.a.a;

import com.besome.sketch.beans.LayoutBean;
import com.besome.sketch.beans.TextBean;
import com.besome.sketch.beans.ViewBean;

import mod.hey.studios.util.Helper;
import pro.sketchware.R;

/**
 * Arabic names for the values the design editor shows, so a person picks a word instead of a code.
 * The raw value is what the editor keeps and what gets written into the project, never the label:
 * a.a.a.sq stays the single source of the raw values because the XML writer reads it too.
 */
public class PropertyNames {

    private PropertyNames() {
    }

    /** Label for a value picked from a list, for the properties whose values are codes. */
    public static String of(String property, int value) {
        int id = idFor(property, value);
        return id == 0 ? sq.a(property, value) : Helper.getResString(id);
    }

    /** Label for a value picked from a list, for the properties whose values are words. */
    public static String of(String property, String value) {
        int id = idForText(property, value);
        return id == 0 ? value : Helper.getResString(id);
    }

    /** Label for a gravity value, which is a bit field rather than one code. */
    public static String gravity(int gravity) {
        StringBuilder out = new StringBuilder();
        for (String token : sq.a(gravity).split(", ")) {
            int id = idForGravity(token);
            if (id == 0) continue;
            if (out.length() > 0) out.append(" و ");
            out.append(Helper.getResString(id));
        }
        return out.length() == 0 ? Helper.getResString(R.string.value_none) : out.toString();
    }

    private static int idFor(String property, int value) {
        switch (property) {
            case "property_layout_width":
            case "property_layout_height":
                if (value == LayoutBean.LAYOUT_MATCH_PARENT) return R.string.value_match_parent;
                if (value == LayoutBean.LAYOUT_WRAP_CONTENT) return R.string.value_wrap_content;
                return 0;
            case "property_orientation":
                if (value == LayoutBean.ORIENTATION_NONE) return R.string.value_none;
                if (value == LayoutBean.ORIENTATION_HORIZONTAL) return R.string.value_horizontal;
                if (value == LayoutBean.ORIENTATION_VERTICAL) return R.string.value_vertical;
                return 0;
            case "property_text_style":
                if (value == TextBean.TEXT_TYPE_NORMAL) return R.string.value_text_normal;
                if (value == TextBean.TEXT_TYPE_BOLD) return R.string.value_text_bold;
                if (value == TextBean.TEXT_TYPE_ITALIC) return R.string.value_text_italic;
                if (value == TextBean.TEXT_TYPE_BOLDITALIC) return R.string.value_text_bold_italic;
                return 0;
            case "property_ime_option":
                if (value == TextBean.IME_OPTION_NORMAL) return R.string.value_ime_normal;
                if (value == TextBean.IME_OPTION_NONE) return R.string.value_none;
                if (value == TextBean.IME_OPTION_GO) return R.string.value_ime_go;
                if (value == TextBean.IME_OPTION_SEARCH) return R.string.value_ime_search;
                if (value == TextBean.IME_OPTION_SEND) return R.string.value_ime_send;
                if (value == TextBean.IME_OPTION_NEXT) return R.string.value_ime_next;
                if (value == TextBean.IME_OPTION_DONE) return R.string.value_ime_done;
                return 0;
            case "property_input_type":
                if (value == TextBean.INPUT_TYPE_TEXT) return R.string.value_input_text;
                if (value == TextBean.INPUT_TYPE_NUMBER_SIGNED) return R.string.value_input_number;
                if (value == TextBean.INPUT_TYPE_NUMBER_DECIMAL) return R.string.value_input_decimal;
                if (value == TextBean.INPUT_TYPE_NUMBER_SIGNED_DECIMAL) return R.string.value_input_number_decimal;
                if (value == TextBean.INPUT_TYPE_PHONE) return R.string.value_input_phone;
                if (value == TextBean.INPUT_TYPE_PASSWORD) return R.string.value_input_password;
                return 0;
            case "property_spinner_mode":
                if (value == ViewBean.SPINNER_MODE_DIALOG) return R.string.value_spinner_dialog;
                if (value == ViewBean.SPINNER_MODE_DROPDOWN) return R.string.value_spinner_dropdown;
                return 0;
            case "property_choice_mode":
                if (value == ViewBean.CHOICE_MODE_NONE) return R.string.value_none;
                if (value == ViewBean.CHOICE_MODE_SINGLE) return R.string.value_choice_single;
                if (value == ViewBean.CHOICE_MODE_MULTI) return R.string.value_choice_multi;
                return 0;
            case "property_first_day_of_week":
                switch (value) {
                    case 1: return R.string.value_day_sunday;
                    case 2: return R.string.value_day_monday;
                    case 3: return R.string.value_day_tuesday;
                    case 4: return R.string.value_day_wednesday;
                    case 5: return R.string.value_day_thursday;
                    case 6: return R.string.value_day_friday;
                    case 7: return R.string.value_day_saturday;
                }
                return 0;
            default:
                return 0;
        }
    }

    private static int idForText(String property, String value) {
        if (value == null) return 0;
        switch (property) {
            case "property_progressbar_style":
                if (value.equals(ViewBean.PROGRESSBAR_STYLE_CIRCLE)) return R.string.value_progress_circle;
                if (value.equals(ViewBean.PROGRESSBAR_STYLE_HORIZONTAL)) return R.string.value_progress_horizontal;
                return 0;
            case "property_scale_type":
                switch (value) {
                    case "FIT_XY": return R.string.value_scale_fit_xy;
                    case "FIT_START": return R.string.value_scale_fit_start;
                    case "FIT_CENTER": return R.string.value_scale_fit_center;
                    case "FIT_END": return R.string.value_scale_fit_end;
                    case "CENTER": return R.string.value_scale_center;
                    case "CENTER_CROP": return R.string.value_scale_center_crop;
                    case "CENTER_INSIDE": return R.string.value_scale_center_inside;
                }
                return 0;
            case "property_ad_size":
                switch (value) {
                    case "BANNER": return R.string.value_ad_banner;
                    case "MEDIUM_RECTANGLE": return R.string.value_ad_medium;
                    case "LARGE_BANNER": return R.string.value_ad_large_banner;
                    case "SMART_BANNER": return R.string.value_ad_smart;
                }
                return 0;
            case "property_indeterminate":
                if (value.equals("true")) return R.string.value_true;
                if (value.equals("false")) return R.string.value_false;
                return 0;
            default:
                return 0;
        }
    }

    private static int idForGravity(String token) {
        switch (token) {
            case "top": return R.string.value_gravity_top;
            case "bottom": return R.string.value_gravity_bottom;
            case "left": return R.string.value_gravity_left;
            case "right": return R.string.value_gravity_right;
            case "center_vertical": return R.string.value_gravity_center_vertical;
            case "center_horizontal": return R.string.value_gravity_center_horizontal;
            case "none": return R.string.value_none;
            default: return 0;
        }
    }
}
