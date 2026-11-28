package ru.fogmap.tracking

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Один источник состояния записи для карты, настроек и навигации
 * (change main-screen-record-button, D2). Чистый объект [RecordingStatus]
 * остаётся расчётом; здесь он подписывается на тумблер и время.
 *
 * Секундный тик живёт только пока запись включена: при выключении он
 * отменяется через flatMapLatest. Ни в БД, ни в DevLog holder не пишет.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RecordingStatusHolder(
    recording: Flow<Boolean>,
    scope: CoroutineScope,
    private val nowMs: () -> Long = { System.currentTimeMillis() },
    private val sinceMs: () -> Long = { TrackingHealth.sinceMs() }
) {
    private val holderScope = CoroutineScope(scope.coroutineContext + SupervisorJob())
    private val tick = MutableStateFlow(nowMs())

    val status: StateFlow<RecordingStatus.Snapshot> = combine(recording, tick) { enabled, now ->
        RecordingStatus.of(enabled, sinceMs(), now)
    }.stateIn(
        scope = holderScope,
        started = SharingStarted.Eagerly,
        initialValue = RecordingStatus.of(false, 0L, nowMs())
    )

    init {
        holderScope.launch {
            recording.flatMapLatest { enabled ->
                if (!enabled) emptyFlow()
                else flow {
                    while (currentCoroutineContext().isActive) {
                        emit(nowMs())
                        delay(TICK_MS)
                    }
                }
            }.collect { tick.value = it }
        }
    }

    companion object {
        const val TICK_MS: Long = 1_000L
    }

    /** Остановить тик и подписку (используется в тестах и при завершении процесса). */
    fun close() {
        holderScope.cancel()
    }
}
