package com.example.todotasks.ui.task.task_list.adapter

import androidx.recyclerview.widget.DiffUtil
import com.example.todotasks.ui.model.TypeTaskListItem

class TaskDiffCallback : DiffUtil.ItemCallback<TypeTaskListItem>() {
    override fun areItemsTheSame(oldItem: TypeTaskListItem, newItem: TypeTaskListItem): Boolean {
        return when {
            oldItem is TypeTaskListItem.HeaderItem && newItem is TypeTaskListItem.HeaderItem ->
                oldItem.header == newItem.header

            oldItem is TypeTaskListItem.TaskItem && newItem is TypeTaskListItem.TaskItem ->
                oldItem.task.id == newItem.task.id

            else -> false
        }
    }


    override fun areContentsTheSame(
        oldItem: TypeTaskListItem,
        newItem: TypeTaskListItem
    ): Boolean {
        return when {
            oldItem is TypeTaskListItem.HeaderItem && newItem is TypeTaskListItem.HeaderItem ->
                oldItem.header == newItem.header

            oldItem is TypeTaskListItem.TaskItem && newItem is TypeTaskListItem.TaskItem ->
                oldItem == newItem

            else -> false
        }
    }

    override fun getChangePayload(oldItem: TypeTaskListItem, newItem: TypeTaskListItem): Any? {
        return if (oldItem is TypeTaskListItem.TaskItem && newItem is TypeTaskListItem.TaskItem) {
            when {
                oldItem.task.tittle != newItem.task.tittle ->
                    TaskPayload.TittleChange(newItem.task.tittle)

                oldItem.task.isCompleted != newItem.task.isCompleted ->
                    TaskPayload.IsCompletedChange(newItem.task.isCompleted)

                oldItem.task.isSelectedToDelete != newItem.task.isSelectedToDelete ->
                    TaskPayload.IsSelectedToDeleteChange(newItem.task.isSelectedToDelete)

                oldItem.task.date != newItem.task.date ->
                    TaskPayload.DateChange(newItem.task.date)

                oldItem.task.subTaskCompleted != newItem.task.subTaskCompleted ->
                    TaskPayload.SubTaskCompletedChange(newItem.task.subTaskCompleted)

                oldItem.isTheLast != newItem.isTheLast ->
                    TaskPayload.IsTheLastChange(newItem.isTheLast)

                else -> null
            }
        } else {
            null
        }
    }
}