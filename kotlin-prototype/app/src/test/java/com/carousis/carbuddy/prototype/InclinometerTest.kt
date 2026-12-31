package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.sqrt

class InclinometerTest {
    @Test fun flatAndKnownTilts() {
        val reference = TiltReference.horizontal()
        val flat = reference.angles(GravityVector(0.0, 0.0, 9.81))!!
        assertEquals(0.0, flat.pitch, 0.001)
        assertEquals(0.0, flat.roll, 0.001)
        val pitch = reference.angles(GravityVector(0.0, 1.0, sqrt(3.0)))!!
        assertEquals(30.0, pitch.pitch, 0.001)
        assertEquals(0.0, pitch.roll, 0.001)
        val roll = reference.angles(GravityVector(-1.0, 0.0, sqrt(3.0)))!!
        assertEquals(-30.0, roll.roll, 0.001)
        assertEquals(0.0, roll.pitch, 0.001)
    }

    @Test fun screenRotationRemapsAxes() {
        val sample = GravityVector(1.0, 2.0, 3.0)
        assertEquals(GravityVector(2.0, -1.0, 3.0), sample.inScreen(1))
        assertEquals(GravityVector(-1.0, -2.0, 3.0), sample.inScreen(2))
        assertEquals(GravityVector(-2.0, 1.0, 3.0), sample.inScreen(3))
    }

    @Test fun mountedVerticalReferenceCanZeroAndMeasureBothAxes() {
        val mounted = GravityVector(0.0, 1.0, 0.0)
        val reference = TiltReference.from(mounted)!!
        val zero = reference.angles(mounted)!!
        assertEquals(0.0, zero.pitch, 0.001)
        assertEquals(0.0, zero.roll, 0.001)
        assertEquals(30.0, reference.angles(GravityVector(1.0, sqrt(3.0), 0.0))!!.roll, 0.001)
        assertEquals(-30.0, reference.angles(GravityVector(0.0, sqrt(3.0), 1.0))!!.pitch, 0.001)
    }

    @Test fun invalidDataAndDegenerateCalibrationDoNotReturnFakeAngles() {
        assertNull(TiltReference.horizontal().angles(GravityVector(0.0, 0.0, 0.0)))
        assertNull(TiltReference.horizontal().angles(GravityVector(Double.NaN, 0.0, 1.0)))
        assertNull(TiltReference.horizontal().angles(GravityVector(1.0, 0.0, 0.0)))
        assertNull(TiltReference.from(GravityVector(1.0, 0.0, 0.0)))
        assertNull(TiltReference.from(GravityVector(0.0, 0.0, 0.0)))
        assertEquals(2.0, GravityVector(0.0, 0.0, 0.0).smooth(GravityVector(10.0, 0.0, 0.0)).x, 0.001)
    }

    @Test fun gaugeEasesAndSettlesExactly() {
        for (target in listOf(25.0, -16.0)) {
            val first = easeAngle(0.0, target)
            assertTrue(kotlin.math.abs(first) < kotlin.math.abs(target))
            assertTrue(first * target > 0.0)
            var current = first
            repeat(100) { current = easeAngle(current, target) }
            assertEquals(target, current, 0.0)
        }
        assertEquals(-179.0, easeAngle(179.0, -179.0), 0.0)
    }

    @Test fun raisedRightEdgeOrNoseRotatesCounterclockwise() {
        assertEquals(-30f, vehicleRotation(30.0), 0f)
        assertEquals(30f, vehicleRotation(-30.0), 0f)
        assertEquals(0f, vehicleRotation(0.0), 0f)
    }
}
