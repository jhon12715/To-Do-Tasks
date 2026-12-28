package com.example.todotasks.ui.task.task_list.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.view.View
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.todotasks.R
import com.example.todotasks.databinding.ItemBinding
import com.example.todotasks.ui.common.extensions.getAppFormatter
import com.example.todotasks.ui.model.ScreenMode
import com.example.todotasks.ui.model.TaskUI
import com.google.android.material.color.MaterialColors
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {

    private val binding = ItemBinding.bind(view)
    private lateinit var item: TaskUI
    private lateinit var callbacks: TaskItemCallbacks
    private lateinit var screenMode: ScreenMode

    fun render(
        itemTask: TaskUI,
        isTheLast: Boolean,
        newScreenMode: ScreenMode,
        itemCallbacks: TaskItemCallbacks
    ) {

        item = itemTask
        callbacks = itemCallbacks
        screenMode = newScreenMode

        renderTittle(item.tittle)
        renderItemByByScreenMode(screenMode)
        renderCheckBoxIsCompletedColor()
        renderBgCard(isTheLast)
    }

    fun renderTittle(tittle: String) = with(binding) {
        tvTaskName.text = tittle
    }

    fun renderItemByByScreenMode(newScreenMode: ScreenMode) {
        renderComponentsByScreenMode(newScreenMode)
        screenMode = newScreenMode
        when (newScreenMode) {
            ScreenMode.NORMAL -> renderModeNormal()
            ScreenMode.DELETE -> renderModeDelete()
            else -> {}
        }
    }

    private fun renderComponentsByScreenMode(screenMode: ScreenMode) = with(binding) {
        cbIsCompleted.isVisible = screenMode != ScreenMode.DELETE
        cbIsSelectedToDelete.isVisible = screenMode == ScreenMode.DELETE
        ivEditTask.isVisible = screenMode != ScreenMode.DELETE
    }

    private fun renderModeNormal() {

        setupCheckbox()
        setupClicks()

    }

    private fun renderCheckBoxIsCompletedColor() {
        val checkedColor = MaterialColors.getColor(
            binding.cbIsCompleted,
            R.attr.colorTaskCompletedColor
        )

        val uncheckedColor = MaterialColors.getColor(
            binding.cbIsCompleted,
            com.google.android.material.R.attr.colorOnSurface
        )

        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf()
        )

        val colors = intArrayOf(
            checkedColor,
            uncheckedColor
        )

        binding.cbIsCompleted.buttonTintList = ColorStateList(states, colors)
    }

    fun renderBgCard(isTheLast: Boolean) {
        if (isTheLast) {
            binding.clTaskItem.setBackgroundResource(R.drawable.bg_card_bottom)
        } else {
            binding.clTaskItem.setBackgroundResource(R.drawable.bg_card_middle)
        }

    }

    fun renderDate(date: LocalDate?) = with(binding) {

        if (date == null || item.isCompleted || screenMode != ScreenMode.NORMAL) {
            tvDate.visibility = View.GONE
            return
        } else {
            tvDate.visibility = View.VISIBLE
            tvDate.text = getDateByDiferenceOfToday(date)
        }
    }

    private fun getDateByDiferenceOfToday(date: LocalDate): String {
        val today = LocalDate.now()
        val dayRest: Long = ChronoUnit.DAYS.between(today, date)
        val dateFormatted = date.format(getAppFormatter())
        val context = binding.root.context

        return when {
            dayRest < 0 -> "${context.getString(R.string.time_remaining_expired)} (${dateFormatted})"
            dayRest == 0L -> context.getString(R.string.time_remaining_today)
            dayRest == 1L -> context.getString(R.string.time_remaining_tomorrow)
            dayRest <= 7L -> "${context.getString(R.string.time_remaining)} " +
                    "$dayRest ${
                        context.getString(R.string.time_remaining_days)
                    } (${dateFormatted})"

            else -> dateFormatted
        }
    }

    fun renderSubTasksCompleted(subTaskCompleted: String) {
        binding.tvTaskCompleted.apply {
            visibility = if (item.totalSubTask == 0 || item.isCompleted || screenMode != ScreenMode.NORMAL) View.GONE else View.VISIBLE
            text = subTaskCompleted
        }
    }

    private fun setupCheckbox() = with(binding) {

        renderIsCompleted(item.isCompleted)

        cbIsCompleted.setOnCheckedChangeListener { _, isChecked ->
            callbacks.updateCompletedTask(item.id, isChecked)
        }
    }

    fun renderIsCompleted(isCompleted: Boolean) = with(binding) {
        cbIsCompleted.apply {
            setOnCheckedChangeListener(null)
            cbIsCompleted.isChecked = isCompleted
            setOnCheckedChangeListener { _, isChecked ->
                callbacks.updateCompletedTask(item.id, isChecked)

            }
        }
        applyItemState(isCompleted)
    }

    private fun setupClicks() = with(binding) {

        ivEditTask.setOnClickListener {
            callbacks.editTask(item)
        }

        clTaskItem.setOnClickListener {
            callbacks.openSubTaskActivity(item.id, item.tittle)
        }

        clTaskItem.setOnLongClickListener {
            callbacks.updateScreenMode(ScreenMode.DELETE)
            callbacks.addTaskToDelete(item)
            true
        }
    }

    private fun applyItemState(isCompleted: Boolean) = with(binding) {
        var attrOnBackground: Int
        var attrBackground: Int
        var textFlags: Int

        if (isCompleted) {
            textFlags = tvTaskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            attrOnBackground = R.attr.colorTaskCompletedColor
            attrBackground = R.attr.colorTaskCompletedBackground

        } else {
            textFlags = tvTaskName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            attrOnBackground = com.google.android.material.R.attr.colorOnSurface
            attrBackground = R.attr.cardItemsBackgroundColor
        }

        renderSubTasksCompleted(item.subTaskCompleted)
        renderDate(item.date)

        val colorOnBackground =
            MaterialColors.getColor(itemView.context, attrOnBackground, Color.BLACK)
        val colorBackground =
            MaterialColors.getColor(itemView.context, attrBackground, Color.BLACK)

        tvTaskName.apply {
            paintFlags = textFlags
            setTextColor(colorOnBackground)
        }
        clTaskItem.backgroundTintList = ColorStateList.valueOf(colorBackground)
        ivEditTask.setColorFilter(colorOnBackground, PorterDuff.Mode.SRC_IN)
    }

    private fun renderModeDelete() = with(binding) {
        tvTaskCompleted.visibility = View.GONE
        tvDate.visibility = View.GONE

        applyItemState(false)
        renderIsSelectedToDelete(item.isSelectedToDelete)
        setupClicksDeleteMode()

    }


    fun renderIsSelectedToDelete(isSelectedToDelete: Boolean) = with(binding) {
        cbIsSelectedToDelete.apply {
            setOnCheckedChangeListener(null)
            isChecked = isSelectedToDelete
            setOnCheckedChangeListener { _, isChecked ->
                if (!isChecked) {
                    callbacks.removeTaskToDelete(item)
                } else {
                    callbacks.addTaskToDelete(item)
                }
            }
        }
    }

    private fun setupClicksDeleteMode() = with(binding) {

        clTaskItem.setOnClickListener {
            cbIsSelectedToDelete.isChecked = !cbIsSelectedToDelete.isChecked
        }

        clTaskItem.setOnLongClickListener {
            true
        }
    }

    fun updateItem(newItem: TaskUI) {
        item = newItem
    }

}