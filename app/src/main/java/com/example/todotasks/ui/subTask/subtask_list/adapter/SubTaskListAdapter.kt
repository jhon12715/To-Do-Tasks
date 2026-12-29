package com.example.todotasks.ui.subTask.subtask_list.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.todotasks.R
import com.example.todotasks.ui.common.adapter.TaskHeaderViewHolder
import com.example.todotasks.ui.model.ScreenMode
import com.example.todotasks.ui.model.TypeSubTaskListItem
import com.example.todotasks.ui.subTask.subtask_list.SubtaskItemCallbacks

class SubTaskListAdapter(
    private val callbacks: SubtaskItemCallbacks
) : ListAdapter<TypeSubTaskListItem, RecyclerView.ViewHolder>(SubTaskDiffCallback()) {

    companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ITEM = 1
    }

    private var screenMode = ScreenMode.NORMAL

    fun setScreenMode(newScreenMode: ScreenMode) {
        screenMode = newScreenMode
        notifyItemRangeChanged(0, itemCount, SubtaskPayload.ScreenModeChange(newScreenMode))
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return when (viewType) {
            TYPE_HEADER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_header, parent, false)
                TaskHeaderViewHolder(view)
            }

            TYPE_ITEM -> {
                val view =
                    LayoutInflater.from(parent.context).inflate(R.layout.item, parent, false)
                SubTaskViewHolder(view)
            }

            else -> error("")
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        val item = getItem(position)
        val latestPayload = payloads.lastOrNull()

        if (latestPayload == null || item !is TypeSubTaskListItem.SubTaskItem) {
            onBindViewHolder(holder, position)
            return
        }

        val subTaskHolder = holder as SubTaskViewHolder

        subTaskHolder.updateItem(item.subTaskUI)

        when (val latestSubtaskPayload = latestPayload as SubtaskPayload) {

            is SubtaskPayload.ScreenModeChange -> {
                val screenMode = latestSubtaskPayload.newScreenMode
                subTaskHolder.renderByScreenMode(screenMode)
            }

            is SubtaskPayload.TittleSubTaskChange -> subTaskHolder.renderTittle(latestSubtaskPayload.newTittle)

            is SubtaskPayload.IsCompletedSubTaskChange -> subTaskHolder.renderIsCompleted(latestSubtaskPayload.newIsCompleted)

            is SubtaskPayload.IsSelectedToDeleteSubTaskChange -> subTaskHolder.renderIsSelectedToDelete(latestSubtaskPayload.isSelectedToDelete)

            is SubtaskPayload.IsTheLastChange -> subTaskHolder.renderBgCard(latestSubtaskPayload.newIsTheLastChange)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        when (val item = getItem(position)) {
            is TypeSubTaskListItem.HeaderItem -> (holder as TaskHeaderViewHolder).render(item.header)
            is TypeSubTaskListItem.SubTaskItem -> {
                (holder as SubTaskViewHolder).render(
                    item.subTaskUI, item.isTheLast, screenMode, callbacks
                )
            }
        }
    }

    override fun getItemId(position: Int): Long {

        return when (val item = getItem(position)) {
            is TypeSubTaskListItem.HeaderItem -> item.header.hashCode().toLong()
            is TypeSubTaskListItem.SubTaskItem -> item.subTaskUI.id
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is TypeSubTaskListItem.HeaderItem -> TYPE_HEADER
            is TypeSubTaskListItem.SubTaskItem -> TYPE_ITEM
        }
    }

    init {
        setHasStableIds(true)
    }
}