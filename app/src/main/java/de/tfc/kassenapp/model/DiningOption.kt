package de.tfc.kassenapp.model

enum class DiningOption(
    val displayName: String,
    val taxRate: Double,
    val taxPercentageHeader: String
) {
    IN_HOUSE("Im Haus", 0.19, "19% USt."),
    TAKEAWAY("Zum Mitnehmen", 0.07, "7% USt.");

    val formattedLabel: String
        get() = "$displayName ($taxPercentageHeader)"
}
