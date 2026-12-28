package com.example.todotasks.ui.subTask.subtask_list.adapter

import com.example.todotasks.ui.model.ScreenMode
import com.example.todotasks.ui.task.task_list.adapter.TaskPayload

/**
 * Project: To Do Tasks
 * Created by: Jhon
 */

sealed interface SubtaskPayload {
    data class ScreenModeChange(val newScreenMode: ScreenMode) : SubtaskPayload
    data class TittleSubTaskChange(val newTittle: String) : SubtaskPayload
    data class IsCompletedSubTaskChange(val newIsCompleted: Boolean) : SubtaskPayload
    data class IsSelectedToDeleteSubTaskChange(val isSelectedToDelete: Boolean) : SubtaskPayload
    data class IsTheLastChange(val newIsTheLastChange: Boolean) : SubtaskPayload
}


