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
            // A legacy saved efficiency preference must no longer override distance/volume.
            context.getSharedPreferences("regional", Context.MODE_PRIVATE).edit().putString("efficiency", "L_PER_100KM").commit()
            val id = prefs.localizedContext(context)
            assertEquals("id", id.resources.configuration.locales[0].toLanguageTag().substringBefore('-'))
            assertEquals(context.resources.configuration.screenWidthDp, id.resources.configuration.screenWidthDp)
            assertEquals(context.resources.configuration.orientation, id.resources.configuration.orientation)
            assertEquals("Terlambat", ResourceText(id).label(DashboardStatus.OVERDUE))
            assertEquals("Catat BBM", id.getString(R.string.text_record_fuel_5f1a8))
            assertEquals("Halaman 3", id.getString(R.string.text_page_arg_6654d, 3))
            assertEquals("RAM total: 9223372036854775807 MiB; tersedia: 0 MiB",
                id.getString(R.string.text_device_ram_total_arg_mib_available_arg_mib_5ed61, Long.MAX_VALUE, 0L))
            assertEquals("Layar: 800 x 480 px; 400 x 240 dp; skala font 1.15",
                id.getString(R.string.text_app_display_arg_x_arg_px_arg_x_arg_dp_font_95f25, 800, 480, 400, 240, 1.15f.toString()))
            assertEquals("Oli Mesin".lowercase(), ResourceText(id).scheduleName("00000000-0000-4000-8000-000000000101", "Engine oil").lowercase())
            assertEquals("Custom oil service", ResourceText(id).scheduleName("00000000-0000-4000-8000-000000000101", "Custom oil service"))
            assertEquals("Engine oil", ResourceText(id).scheduleName(null, "Engine oil"))
            val units = prefs.units()
            assertEquals("1,5", units.quantity(BigDecimal("1.5")))
            assertEquals(185123L, units.readKm(units.distanceInput(185123L)!!))
            assertEquals(20001L, units.readMl(units.volumeInput(20001L)!!))
            assertEquals("USD", prefs.currency().code)
            assertEquals("Reading conflicts with mileage history. For 2024-01-01, enter between 100 and 200 mi.",
                id.localizedError(IllegalArgumentException("Reading conflicts with mileage history. For 2024-01-01, enter between 100 and 200 km.")))
            prefs.setLanguage("en")
            val en = prefs.localizedContext(context)
            assertEquals("Overdue", ResourceText(en).label(DashboardStatus.OVERDUE))
            assertEquals("Page 3", en.getString(R.string.text_page_arg_6654d, 3))
            assertEquals("Device RAM total: 9223372036854775807 MiB; available: 0 MiB",
                en.getString(R.string.text_device_ram_total_arg_mib_available_arg_mib_5ed61, Long.MAX_VALUE, 0L))
            assertEquals("\$10,000.00", prefs.currency().format(10000L))
            assertEquals(DistanceUnit.MI, prefs.units().distance)
            assertEquals(VolumeUnit.UK_GALLON, prefs.units().volume)
            assertEquals("UK mpg", RegionalPreferences(context).units().efficiencySymbol)
            prefs.setVolume(VolumeUnit.LITER)
            assertEquals("mi/L", prefs.units().efficiencySymbol)
            prefs.setDistance(DistanceUnit.KM)
            assertEquals("km/L", prefs.units().efficiencySymbol)
            prefs.setLanguage("system")
            assertSame(context, prefs.localizedContext(context))
            assertEquals("Overdue", ResourceText(prefs.localizedContext(context)).label(DashboardStatus.OVERDUE))
        } finally {
            context.getSharedPreferences("regional", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }
}
