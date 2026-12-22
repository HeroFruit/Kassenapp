package de.tfc.kassenapp.model

enum class DiningOption(
    val displayName: String
) {
    IN_HOUSE("Standard"),
    TAKEAWAY("Standard"),
    NO_VAT("Standard");

    val formattedLabel: String
        get() = displayName
}
