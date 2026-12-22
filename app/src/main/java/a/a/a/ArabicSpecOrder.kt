package a.a.a

/**
 * The block view is a closed prebuilt class (app/libs/a.a.a-important-classes.jar). It splits the
 * spec string into words and fields and lays them out left to right; it has no RTL support and
 * cannot be changed from here. An Arabic sentence written in reading order therefore comes out with
 * its words in the opposite order ("عند إنشاء الشاشة" renders as "الشاشة إنشاء عند").
 *
 * The fix is on the content side: hand the view the spec's tokens in display order, the reverse of
 * the reading order, so the left-to-right layout puts the first word of the sentence on the right,
 * where an Arabic reader starts. No word is translated or flipped, and Latin tokens (SHA-256, UUID)
 * and field placeholders keep their own text; only the order of the whole tokens changes.
 *
 * Stage 1 applies this to the pilot blocks in [PILOT] only, so it can be judged on a screenshot
 * before it reaches every block. Stage 2 applies it to every spec. The unmodified originals stay in
 * app/src/main/res/values-ar/block_strings.xml and in the extra block literals, so reverting is
 * deleting the [display] calls. If the closed block class is ever replaced, this must be reverted:
 * it compensates for that class, it is not the correct Arabic word order on its own.
 */
object ArabicSpecOrder {

    /**
     * Stage 1 pilot, chosen to cover the awkward cases: a block with one field, one with two, one
     * with a Latin/numeric token (SHA-256 and UUID), one with a dropdown (%m.visible), one where a
     * field sits mid-sentence, and the event header block.
     */
    @JvmField
    val PILOT: Set<String> = setOf(
        "doToast",
        "copyToClipboard",
        "addListInt",
        "calendarSetTime",
        "setVisible",
        "dialogCancelButton",
        "bluetoothConnectGetRandomUuid",
        "securitySha256Text",
        "fileutilcopydir",
        "initializeLogic"
    )

    /**
     * Stage 2: every block, not just the pilot. Set false to go back to the pilot-only set.
     */
    @JvmField
    var allBlocks: Boolean = true

    /** Set false to render the unmodified specs, so the pilot screen can show before and after. */
    @JvmField
    @Volatile
    var enabled: Boolean = true

    /** True when this block's spec is written in display order, so its fields are reversed too. */
    @JvmStatic
    fun transforms(key: String?): Boolean =
        enabled && key != null && (allBlocks || PILOT.contains(key))

    /**
     * The parameters in the order the block's child views hold them. A saved block stores them in
     * logical order, so a display-order block has to be reversed before it is laid into the views.
     */
    @JvmStatic
    fun viewOrder(key: String?, parameters: MutableList<String>): List<String> {
        if (!transforms(key)) return parameters
        val copy = ArrayList(parameters)
        java.util.Collections.reverse(copy)
        return copy
    }

    @JvmStatic
    fun display(key: String, spec: String): String =
        if (enabled && PILOT.contains(key)) reversed(spec) else spec

    /** Reverses the order of the whitespace-separated tokens, one line at a time. */
    @JvmStatic
    fun reversed(spec: String): String {
        if (spec.isEmpty()) return spec
        val lines = spec.split("\n")
        val out = StringBuilder(spec.length + 8)
        for ((index, line) in lines.withIndex()) {
            if (index > 0) out.append('\n')
            val tokens = line.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (tokens.size < 2) {
                out.append(line)
            } else {
                out.append(tokens.reversed().joinToString(" "))
            }
        }
        return out.toString()
    }
}
