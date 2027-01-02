package com.carousis.carbuddy.prototype

import android.content.Context
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.math.BigDecimal

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "en-rUS")
class LocalizationResourceTest {
    @Test fun independentPreferencesAndLocalizedResources() {
        val context: Context = RuntimeEnvironment.getApplication()
        val prefs = RegionalPreferences(context)
        try {
            prefs.setLanguage("id")
            prefs.setCurrency("USD")
            prefs.setDistance(DistanceUnit.MI)
            prefs.setVolume(VolumeUnit.UK_GALLON)
            prefs.setEfficiency(EfficiencyUnit.US_MPG)
            val id = prefs.localizedContext(context)
            assertEquals("id", id.resources.configuration.locales[0].toLanguageTag().substringBefore('-'))
            assertEquals(context.resources.configuration.screenWidthDp, id.resources.configuration.screenWidthDp)
            assertEquals(context.resources.configuration.orientation, id.resources.configuration.orientation)
            assertEquals("Terlambat", ResourceText(id).label(DashboardStatus.OVERDUE))
            assertEquals("Catat BBM", id.getString(R.string.text_record_fuel_5f1a8))
            assertEquals("Oli Mesin".lowercase(), ResourceText(id).scheduleName("00000000-0000-4000-8000-000000000101", "Engine oil").lowercase())
            assertEquals("Custom oil service", ResourceText(id).scheduleName("00000000-0000-4000-8000-000000000101", "Custom oil service"))
            assertEquals("Engine oil", ResourceText(id).scheduleName(null, "Engine oil"))
            val units = prefs.units()
            assertEquals("1,5", units.quantity(BigDecimal("1.5")))
            assertEquals(185123L, units.readKm(units.distanceInput(185123L)!!))
            assertEquals(20001L, units.readMl(units.volumeInput(20001L)!!))
            assertEquals("USD", prefs.currency().code)
            prefs.setLanguage("en")
            assertEquals("Overdue", ResourceText(prefs.localizedContext(context)).label(DashboardStatus.OVERDUE))
            assertEquals("\$10,000.00", prefs.currency().format(10000L))
            assertEquals(DistanceUnit.MI, prefs.units().distance)
            assertEquals(VolumeUnit.UK_GALLON, prefs.units().volume)
            assertEquals(EfficiencyUnit.US_MPG, prefs.units().efficiency)
            prefs.setLanguage("system")
            assertSame(context, prefs.localizedContext(context))
            assertEquals("Overdue", ResourceText(prefs.localizedContext(context)).label(DashboardStatus.OVERDUE))
        } finally {
            context.getSharedPreferences("regional", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }
}
