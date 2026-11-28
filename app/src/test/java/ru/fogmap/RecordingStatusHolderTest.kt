package ru.fogmap

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.fogmap.tracking.RecordingStatus.State
import ru.fogmap.tracking.RecordingStatusHolder

/**
 * change main-screen-record-button, задача 1.1: общий статус записи.
 * Проверяем переходы OFF -> LIVE -> STALE и что тик не работает, когда
 * запись выключена. Holder не имеет зависимостей от БД и DevLog.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RecordingStatusHolderTest {

    @Test
    fun `выключенная запись не тикает`() = runTest {
        val recording = MutableStateFlow(false)
        var now = 1_000_000L
        val holder = RecordingStatusHolder(recording, this, { now }, { 0L })

        assertEquals(State.OFF, holder.status.value.state)
        advanceTimeBy(5_000)
        assertEquals(State.OFF, holder.status.value.state)
        holder.close()
    }

    @Test
    fun `включение дает LIVE, а тишина переводит в STALE`() = runTest {
        val recording = MutableStateFlow(false)
        var now = 1_000_000L
        var since = 0L
        val holder = RecordingStatusHolder(recording, this, { now }, { since })

        recording.value = true
        since = now
        advanceTimeBy(1)
        assertEquals(State.LIVE, holder.status.value.state)

        now += 241_000L
        advanceTimeBy(241_000)
        assertEquals(State.STALE, holder.status.value.state)

        recording.value = false
        advanceTimeBy(1)
        assertEquals(State.OFF, holder.status.value.state)
        holder.close()
    }
}
