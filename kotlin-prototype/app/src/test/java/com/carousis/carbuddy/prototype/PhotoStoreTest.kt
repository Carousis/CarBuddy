package com.carousis.carbuddy.prototype

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.SQLiteMode
import org.robolectric.shadows.ShadowAlertDialog
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PhotoStoreTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val photos get() = PhotoStore(context)
    private val path = "vehicle_photos/abcd.png"
    private val file get() = File(context.filesDir, path)

    @After fun cleanup() { file.delete() }

    private fun fixture(width: Int, height: Int) {
        file.parentFile!!.mkdirs()
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            bitmap.eraseColor(Color.RED)
            val side = minOf(width, height)
            val x = (width - side) / 2f
            val y = (height - side) / 2f
            Canvas(bitmap).drawRect(x, y, x + side, y + side, Paint().apply { color = Color.GREEN })
            file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        } finally { bitmap.recycle() }
    }

    @Test fun squareProfileCoversPhysicalPixelsAtDifferentDensities() {
        fixture(1200, 800)
        // Old longest-edge 216 cap yielded only 150 x 100 for this source.
        val legacy = requireNotNull(photos.thumbnail(path))
        try { assertEquals(150, legacy.width); assertEquals(100, legacy.height) }
        finally { legacy.recycle() }
        val original = file.readBytes()
        for (size in listOf(64, 72, 96, 192, 216, 288, 384)) {
            val avatar = requireNotNull(photos.profileThumbnail(path, size))
            try {
                assertEquals(size, avatar.width)
                assertEquals(size, avatar.height)
                assertEquals(Color.GREEN, avatar.getPixel(size / 2, size / 2))
                assertEquals(Color.GREEN, avatar.getPixel(2, 2))
            } finally { avatar.recycle() }
        }
        assertArrayEquals(original, file.readBytes())
    }

    @Test fun portraitAndWidePhotosKeepCenteredCrop() {
        for ((width, height) in listOf(800 to 1200, 1200 to 400)) {
            fixture(width, height)
            val avatar = requireNotNull(photos.profileThumbnail(path, 288))
            try {
                assertEquals(288, avatar.width)
                assertEquals(288, avatar.height)
                assertEquals(Color.GREEN, avatar.getPixel(2, 2))
            } finally { avatar.recycle() }
        }
    }

    @Test fun smallPhotosAreNotUpscaledAndHugeRequestIsBounded() {
        fixture(100, 80)
        val small = requireNotNull(photos.profileThumbnail(path, 384))
        try { assertEquals(80, small.width); assertEquals(80, small.height) }
        finally { small.recycle() }
        fixture(1200, 1200)
        val capped = requireNotNull(photos.profileThumbnail(path, 2000))
        try { assertEquals(512, capped.width); assertEquals(512, capped.height) }
        finally { capped.recycle() }
    }

    private fun views(view: View): Sequence<View> = sequence {
        yield(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) yieldAll(views(view.getChildAt(i)))
    }

    @Test
    @Config(qualifiers = "w400dp-h800dp-port-xxhdpi")
    @SQLiteMode(SQLiteMode.Mode.NATIVE)
    fun homeSettingsAndEditUsePhysicalPixelThumbnails() {
        context.deleteDatabase("carbuddy.sqlite")
        fixture(1200, 800)
        try {
            Store(context).use { store ->
                store.addCar(VehicleDetails("Suzuki", "Aerio", 2004, photoPath = path), 1000, today())
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val content = controller.get().findViewById<View>(android.R.id.content)
                fun checkPhoto(root: View, description: String, expected: Int) {
                    val image = views(root).filterIsInstance<ImageView>().single { it.contentDescription == description }
                    val bitmap = (image.drawable as BitmapDrawable).bitmap
                    assertEquals(expected, image.layoutParams.width)
                    assertEquals(expected, bitmap.width)
                    assertEquals(expected, bitmap.height)
                }
                checkPhoto(content, "Suzuki Aerio photo", 192)
                views(content).filterIsInstance<ImageButton>().single { it.contentDescription == "Settings" }.performClick()
                checkPhoto(content, "Suzuki Aerio photo", 216)
                views(content).filterIsInstance<android.widget.ImageButton>().single { it.contentDescription == "Edit Car Profile" }.performClick()
                val dialog = ShadowAlertDialog.getLatestAlertDialog()
                checkPhoto(dialog.window!!.decorView, "Vehicle photo", 288)
                val remove = views(dialog.window!!.decorView).filterIsInstance<ImageButton>().single { it.contentDescription == "Remove photo" }
                assertEquals(View.VISIBLE, remove.visibility)
                assertTrue(remove.performClick())
                assertEquals(View.GONE, remove.visibility)
                assertEquals(View.GONE, views(dialog.window!!.decorView).filterIsInstance<ImageView>().single { it.contentDescription == "Vehicle photo" }.visibility)
                dialog.dismiss()
                Store(context).use { assertEquals(path, it.cars().single().details.photoPath) }
                assertTrue(file.exists())
            } finally { controller.pause().stop().destroy() }
        } finally { context.deleteDatabase("carbuddy.sqlite") }
    }

    @Test fun missingInvalidOrCorruptPhotoReturnsNull() {
        assertNull(photos.profileThumbnail(null, 288))
        assertNull(photos.profileThumbnail(path, 288))
        assertNull(photos.profileThumbnail("../bad.png", 288))
        file.parentFile!!.mkdirs()
        file.writeText("not an image")
        assertNull(photos.profileThumbnail(path, 288))
    }
}
