package a.a.a;

import com.besome.sketch.beans.BlockBean;

/**
 * The block view, with the parameter list put back in logical order on the way out.
 *
 * <p>{@link Rs#getBean()} builds the parameter list by walking the block's child views in visual
 * order. For a block whose spec was written in display order (see {@link ArabicSpecOrder}) the
 * visual order is the reverse of the order the code generator expects, so a two-field block would
 * save its values the wrong way round and generate wrong Java that still compiles. Reversing the
 * list here fixes every save, copy, paste and undo path at once, because they all go through
 * getBean(). The stored bean stays in logical order, which is what the generator, the parameter
 * type list and the existing projects all use.
 */
public class RsArabic extends Rs {

    public RsArabic(android.content.Context context, int id, String spec, String type, String typeName) {
        super(context, id, spec, type, typeName);
    }

    public RsArabic(android.content.Context context, int id, String spec, String type, String typeName, String opCode) {
        super(context, id, spec, type, typeName, opCode);
    }

    @Override
    public BlockBean getBean() {
        BlockBean bean = super.getBean();
        if (bean != null && ArabicSpecOrder.transforms(bean.opCode)) {
            java.util.Collections.reverse(bean.parameters);
        }
        return bean;
    }
}
