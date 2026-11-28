package ru.fogmap.ui

import ru.fogmap.tracking.RecordingStatus

/**
 * Видимость индикатора записи в нижней навигации
 * (change main-screen-record-button, D5): точка показывает реальную запись,
 * а не включённый тумблер.
 */
object RecordingBadge {
    fun visible(status: RecordingStatus.Snapshot): Boolean =
        status.state == RecordingStatus.State.LIVE
}
