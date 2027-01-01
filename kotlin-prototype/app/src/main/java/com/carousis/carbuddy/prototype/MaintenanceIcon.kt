package com.carousis.carbuddy.prototype

// Seed template identity is stable across name edits and localization. Custom tasks
// have no reliable category, so use the generic maintenance icon.
internal fun maintenanceIcon(templateId: String?): Int = when (templateId) {
    "00000000-0000-4000-8000-000000000101" -> R.drawable.ic_oil
    "00000000-0000-4000-8000-000000000102" -> R.drawable.ic_oil_filter
    "00000000-0000-4000-8000-000000000103" -> R.drawable.ic_air_filter
    "00000000-0000-4000-8000-000000000104" -> R.drawable.ic_tire
    "00000000-0000-4000-8000-000000000105" -> R.drawable.ic_transmission
    "00000000-0000-4000-8000-000000000106" -> R.drawable.ic_coolant
    "00000000-0000-4000-8000-000000000107" -> R.drawable.ic_brake
    "00000000-0000-4000-8000-000000000108" -> R.drawable.ic_belt
    "00000000-0000-4000-8000-000000000109" -> R.drawable.ic_battery
    "00000000-0000-4000-8000-000000000110" -> R.drawable.ic_tire_rotation
    else -> R.drawable.ic_maintenance
}
