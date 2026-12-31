package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test

class ServiceRecordTest {
    @Test fun quantitiesAndTotals() {
        assertEquals(1250L, parseQuantity("1.25"))
        assertEquals(1000L, parseQuantity("1"))
        assertThrows(IllegalArgumentException::class.java) { parseQuantity("0") }
        assertThrows(IllegalArgumentException::class.java) { parseQuantity("0.0001") }
        val item = ServiceItem("Oil", ItemCategory.PART, 1500, 3)
        assertEquals(5L, item.subtotal()!!)
        assertEquals(ServiceTotal(0, false), serviceTotal(listOf(item.copy(unitPrice = 0))))
        assertEquals(ServiceTotal(0, true), serviceTotal(listOf(item.copy(unitPrice = null))))
        assertEquals(ServiceTotal(5, true), serviceTotal(listOf(item, item.copy(unitPrice = null))))
        assertThrows(IllegalStateException::class.java) { item.copy(unitPrice = Long.MAX_VALUE).subtotal() }
    }
}
