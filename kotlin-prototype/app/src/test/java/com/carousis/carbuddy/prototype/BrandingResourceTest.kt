package com.carousis.carbuddy.prototype

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class BrandingResourceTest {
    @Test
    @Config(sdk = [24])
    fun legacyLauncherUsesBitmap() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(R.mipmap.ic_launcher, context.applicationInfo.icon)
        assertEquals("BitmapDrawable", context.getDrawable(R.mipmap.ic_launcher)?.javaClass?.simpleName)
        assertNotNull(context.getDrawable(R.drawable.ic_carbuddy))
        assertNotNull(context.getDrawable(R.drawable.carbuddy_wordmark))
    }

    @Test
    @Config(sdk = [28])
    fun modernLauncherUsesAdaptiveIcon() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(R.mipmap.ic_launcher, context.applicationInfo.icon)
        assertEquals("AdaptiveIconDrawable", context.getDrawable(R.mipmap.ic_launcher)?.javaClass?.simpleName)
    }
}
