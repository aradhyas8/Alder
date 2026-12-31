package dev.alder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AfrRetryScheduleTest {
    @Test fun retriesAreBoundedAndAllowTheDisplayListToRecover() {
        val delays = (0..3).map { AfrRetrySchedule.delay(it)!! }
        assertEquals(listOf(250L, 1000L, 3000L, 8000L), delays)
        assertEquals(12250L, delays.sum())
        assertNull(AfrRetrySchedule.delay(-1))
        assertNull(AfrRetrySchedule.delay(4))
    }
}
