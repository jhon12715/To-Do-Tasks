package com.example.todotasks.ui.task.task_list.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.todotasks.R
import com.example.todotasks.ui.common.adapter.TaskHeaderViewHolder
import com.example.todotasks.ui.model.ScreenMode
import com.example.todotasks.ui.model.TypeTaskListItem

class TaskListAdapter(
    private val callbacks: TaskItemCallbacks
) : ListAdapter<TypeTaskListItem, RecyclerView.ViewHolder>(TaskDiffCallback()) {

    companion object {
        const val TYPE_HEADER_TASK = 0
        const val TYPE_ITEM_TASK = 1
    }

    private var screenMode: ScreenMode = ScreenMode.NORMAL

    fun updateScreenMode(newScreenMode: ScreenMode) {
        screenMode = newScreenMode
        notifyItemRangeChanged(0, itemCount, TaskPayload.ScreenModeChange(newScreenMode))
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER_TASK -> {
                val view = inflater.inflate(R.layout.item_header, parent, false)
                TaskHeaderViewHolder(view)
            }

            TYPE_ITEM_TASK -> {
                val view = inflater.inflate(R.layout.item, parent, false)
                TaskViewHolder(view)
            }

            else -> error("Unknown view type")
        }


    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder, position: Int, payloads: MutableList<Any>) {
        val item = getItem(position)
        val latestPayload = payloads.lastOrNull()
        if (item is TypeTaskListItem.TaskItem && latestPayload != null){
            val holderItem = holder as TaskViewHolder
            holderItem.updateItem(item.task)
            when(val latestTaskPayload = latestPayload as TaskPayload){
                is TaskPayload.TittleChange -> holderItem.renderTittle(latestTaskPayload.newTittle)
                is TaskPayload.IsCompletedChange -> holderItem.renderIsCompleted(latestTaskPayload.newIsCompleted)
                is TaskPayload.IsSelectedToDeleteChange -> holderItem.renderIsSelectedToDelete(latestTaskPayload.newIsSelectedToDeleteChange)
                is TaskPayload.DateChange -> holderItem.renderDate(latestTaskPayload.newDate)
                is TaskPayload.SubTaskCompletedChange -> holderItem.renderSubTasksCompleted(latestTaskPayload.newSubTaskCompleted)
                is TaskPayload.ScreenModeChange -> holderItem.renderItemByByScreenMode(latestTaskPayload.newScreenMode)
                is TaskPayload.IsTheLastChange -> holderItem.renderBgCard(latestTaskPayload.newIsTheLastChange)
            }
            return
        }

        onBindViewHolder(holder, position)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        when (val item = getItem(position)) {
            is TypeTaskListItem.HeaderItem -> {
                (holder as TaskHeaderViewHolder).render(item.header)
            }

            is TypeTaskListItem.TaskItem -> {
                (holder as TaskViewHolder).render(item.task, item.isTheLast, screenMode, callbacks)
            }
        }
    }

    override fun getItemId(position: Int): Long {
        return when (getItemViewType(position)) {
            TYPE_HEADER_TASK -> -getItem(position).hashCode().toLong()
            TYPE_ITEM_TASK -> (super.getItem(position) as TypeTaskListItem.TaskItem).task.id
            else -> -1000L
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is TypeTaskListItem.HeaderItem -> TYPE_HEADER_TASK
            is TypeTaskListItem.TaskItem -> TYPE_ITEM_TASK
        }
    }

    init {
        setHasStableIds(true)
    }

}