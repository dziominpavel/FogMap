package ru.fogmap

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.fogmap.tracking.RecordingStatus
import ru.fogmap.ui.RecordingBadge

/** change main-screen-record-button, задача 4.1: индикатор только при LIVE. */
class RecordingBadgeTest {

    @Test
    fun `выключенная запись точку не показывает`() {
        assertFalse(RecordingBadge.visible(RecordingStatus.Snapshot(RecordingStatus.State.OFF, 0L)))
    }

    @Test
    fun `идущая запись показывает точку`() {
        assertTrue(RecordingBadge.visible(RecordingStatus.Snapshot(RecordingStatus.State.LIVE, 5_000L)))
    }

    @Test
    fun `тишина без фиксов точку не показывает`() {
        assertFalse(RecordingBadge.visible(RecordingStatus.Snapshot(RecordingStatus.State.STALE, 240_000L)))
    }
}
