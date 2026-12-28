package com.example.todotasks.ui.task.task_list.adapter

import com.example.todotasks.ui.model.ScreenMode
import java.time.LocalDate

/**
 * Project: To Do Tasks
 * Created by: Jhon
 */

sealed interface TaskPayload {
    data class TittleChange(val newTittle: String) : TaskPayload
    data class IsCompletedChange(val newIsCompleted: Boolean) : TaskPayload
    data class IsSelectedToDeleteChange(val newIsSelectedToDeleteChange: Boolean) : TaskPayload
    data class DateChange(val newDate: LocalDate?) : TaskPayload
    data class SubTaskCompletedChange(val newSubTaskCompleted: String) : TaskPayload
    data class ScreenModeChange(val newScreenMode: ScreenMode) : TaskPayload
    data class IsTheLastChange(val newIsTheLastChange: Boolean) : TaskPayload
}