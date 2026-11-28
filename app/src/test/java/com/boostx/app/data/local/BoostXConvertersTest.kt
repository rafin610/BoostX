package com.boostx.app.data.local

import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.ScreenOrientation
import org.junit.Assert.assertEquals
import org.junit.Test

class BoostXConvertersTest {

    private val converters = BoostXConverters()

    @Test
    fun converters_roundTripAllEnumsAndFallbackSafely() {
        ScreenOrientation.entries.forEach { value ->
            assertEquals(value, converters.toScreenOrientation(converters.fromScreenOrientation(value)))
        }
        CleanupAggressiveness.entries.forEach { value ->
            assertEquals(
                value,
                converters.toCleanupAggressiveness(converters.fromCleanupAggressiveness(value)),
            )
        }
        CleanupMode.entries.forEach { value ->
            assertEquals(value, converters.toCleanupMode(converters.fromCleanupMode(value)))
        }
        CleanupTrigger.entries.forEach { value ->
            assertEquals(value, converters.toCleanupTrigger(converters.fromCleanupTrigger(value)))
        }

        assertEquals(ScreenOrientation.AUTO, converters.toScreenOrientation("UNKNOWN"))
        assertEquals(CleanupAggressiveness.BALANCED, converters.toCleanupAggressiveness("UNKNOWN"))
        assertEquals(CleanupMode.NORMAL, converters.toCleanupMode("UNKNOWN"))
        assertEquals(CleanupTrigger.MANUAL, converters.toCleanupTrigger("UNKNOWN"))
    }
}
