package com.carousis.carbuddy.prototype

import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

/** Gravity in screen coordinates (X right, Y top, Z out of the screen). */
internal data class GravityVector(val x: Double, val y: Double, val z: Double) {
    fun dot(other: GravityVector) = x * other.x + y * other.y + z * other.z
    operator fun times(scale: Double) = GravityVector(x * scale, y * scale, z * scale)
    operator fun plus(other: GravityVector) = GravityVector(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: GravityVector) = GravityVector(x - other.x, y - other.y, z - other.z)
    fun cross(other: GravityVector) = GravityVector(
        y * other.z - z * other.y, z * other.x - x * other.z, x * other.y - y * other.x
    )
    fun normalized(): GravityVector? {
        val length = sqrt(dot(this))
        return if (length.isFinite() && length > 0.000001) this * (1.0 / length) else null
    }

    fun inScreen(rotation: Int) = when (rotation) {
        1 -> GravityVector(y, -x, z)
        2 -> GravityVector(-x, -y, z)
        3 -> GravityVector(-y, x, z)
        else -> this
    }

    // Low-pass fallback for accelerometers; gravity sensors already provide a filtered vector.
    fun smooth(next: GravityVector) = this * 0.8 + next * 0.2
}

internal data class Tilt(val pitch: Double, val roll: Double)

/** Local reference plane, optionally zeroed on a stationary mounted device. */
internal class TiltReference private constructor(
    private val up: GravityVector, private val right: GravityVector, private val forward: GravityVector
) {
    fun angles(gravity: GravityVector): Tilt? {
        val vector = gravity.normalized() ?: return null
        val vertical = vector.dot(up)
        val sideways = vector.dot(right)
        val lengthwise = vector.dot(forward)
        val pitchPlane = hypot(lengthwise, vertical)
        if (pitchPlane < 0.000001) return null // Pitch is undefined at a pure sideways 90° tilt.
        return Tilt(
            Math.toDegrees(atan2(lengthwise, vertical)),
            Math.toDegrees(atan2(sideways, pitchPlane))
        )
    }

    companion object {
        fun horizontal() = requireNotNull(from(GravityVector(0.0, 0.0, 1.0)))

        fun from(gravity: GravityVector): TiltReference? {
            val up = gravity.normalized() ?: return null
            val screenRight = GravityVector(1.0, 0.0, 0.0)
            val projected = screenRight - up * screenRight.dot(up)
            // Near vertical screen-right, pitch/roll axes cannot be reliably separated.
            if (projected.dot(projected) < 0.01) return null
            val right = projected.normalized() ?: return null
            return TiltReference(up, right, up.cross(right))
        }
    }
}

/** Ease toward the latest reading and settle exactly; do not sweep through a pitch wrap. */
internal fun easeAngle(current: Double, target: Double): Double =
    if (kotlin.math.abs(target - current) <= 0.1 || kotlin.math.abs(target - current) > 180.0) target
    else current + (target - current) * 0.35

/** Canvas positive rotation is clockwise; raised screen-right / nose must rotate counterclockwise. */
internal fun vehicleRotation(angle: Double): Float = -angle.toFloat()
