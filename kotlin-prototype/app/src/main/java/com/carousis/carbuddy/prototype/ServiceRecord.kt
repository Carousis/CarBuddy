package com.carousis.carbuddy.prototype

import java.math.BigDecimal
import java.math.RoundingMode

internal enum class ItemCategory(val key: String, val label: String) {
    PART("parts", "Part"), LABOR("labor", "Labor"), COMBINED("package", "Combined"), OTHER("other", "Other")
}

internal data class ServiceItem(
    val name: String, val category: ItemCategory, val quantityMilli: Long, val unitPrice: Long?, val priorExpenseId: String? = null
) {
    fun subtotal(): Long? {
        require(name.isNotBlank()) { "Enter an item description." }
        require(quantityMilli > 0) { "Quantity must be positive." }
        require(unitPrice == null || unitPrice >= 0) { "Price cannot be negative." }
        require(priorExpenseId == null || (category == ItemCategory.PART && unitPrice != null)) {
            "Only priced part items can link to a prior purchase."
        }
        return unitPrice?.let {
            try {
                BigDecimal.valueOf(it).multiply(BigDecimal.valueOf(quantityMilli, 3))
                    .setScale(0, RoundingMode.HALF_UP).longValueExact()
            } catch (_: ArithmeticException) { error("Item subtotal is too large.") }
        }
    }
}

internal data class ServiceTotal(val known: Long, val incomplete: Boolean, val alreadyPaid: Long = 0) {
    val payable: Long get() = known - alreadyPaid
}

internal fun serviceTotal(items: List<ServiceItem>): ServiceTotal {
    var known = 0L
    var incomplete = items.isEmpty()
    var alreadyPaid = 0L
    for (item in items) {
        val subtotal = item.subtotal()
        if (subtotal == null) incomplete = true
        else {
            require(subtotal <= Long.MAX_VALUE - known) { "Service total is too large." }
            known += subtotal
            if (item.priorExpenseId != null) alreadyPaid += subtotal
        }
    }
    return ServiceTotal(known, incomplete, alreadyPaid)
}

internal fun parseQuantity(text: String): Long {
    require(Regex("[0-9]+(\\.[0-9]{1,3})?").matches(text)) { "Enter a quantity with up to 3 decimal places." }
    return try {
        BigDecimal(text).movePointRight(3).longValueExact().also {
            require(it > 0) { "Quantity must be positive." }
        }
    } catch (_: ArithmeticException) { error("Quantity is too large.") }
}

internal data class ServiceRecord(
    val id: String, val date: String, val km: Long?, val workshop: String?, val notes: String?,
    val readingId: String?, val editable: Boolean, val items: List<ServiceItem>,
    val scheduleIds: Set<String>
)

internal data class ServiceMaintenanceOption(val schedule: Schedule, val status: DashboardStatus)
