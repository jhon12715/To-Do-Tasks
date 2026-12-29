package com.example.todotasks.ui.subTask.subtask_list.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.todotasks.R
import com.example.todotasks.databinding.ItemBinding
import com.example.todotasks.ui.model.ScreenMode
import com.example.todotasks.ui.model.SubTaskUI
import com.example.todotasks.ui.subTask.subtask_list.SubtaskItemCallbacks
import com.google.android.material.color.MaterialColors
import com.google.android.material.R as MaterialR

class SubTaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {


    private val binding = ItemBinding.bind(view)
    private lateinit var item: SubTaskUI
    private lateinit var screenMode: ScreenMode
    private lateinit var callbacks: SubtaskItemCallbacks

    fun render(
        itemToRender: SubTaskUI,
        isTheLast: Boolean,
        screenModeToViewHolder: ScreenMode,
        callbacksToViewHolder: SubtaskItemCallbacks
    ) {

        item = itemToRender
        callbacks = callbacksToViewHolder
        screenMode = screenModeToViewHolder

        renderTittle(item.tittle)
        hideUnnecessaryUI()
        renderByScreenMode(screenMode)
        renderBgCard(isTheLast)

    }

    private fun hideUnnecessaryUI() = with(binding) {
        ivEditTask.visibility = View.GONE
        tvTaskCompleted.visibility = View.GONE
        tvDate.visibility = View.GONE
    }

    fun renderTittle(newTittle: String) {
        binding.tvTaskName.text = newTittle
    }

    fun renderByScreenMode(screenMode: ScreenMode) {
        when (screenMode) {
            ScreenMode.NORMAL -> changeScreenModeNormal()
            ScreenMode.DELETE -> changeScreenModeDelete()
            else -> {}
        }
    }

    fun renderBgCard(isTheLast: Boolean) {
        if (isTheLast) {
            binding.clTaskItem.setBackgroundResource(R.drawable.bg_card_bottom)
        } else {
            binding.clTaskItem.setBackgroundResource(R.drawable.bg_card_middle)
        }

    }

    fun renderIsCompleted(newIsCompleted: Boolean) = with(binding.cbIsCompleted) {
        binding.cbIsCompleted.setOnCheckedChangeListener(null)
        isChecked = newIsCompleted
        setOnCheckedChangeListener { _, isChecked ->
            callbacks.updateSubTaskCompleted(item.id, isChecked)

        }

        applyItemState(newIsCompleted)
    }

    fun renderIsSelectedToDelete(newIsSelectedToDelete: Boolean) =
        with(binding.cbIsSelectedToDelete) {
            setOnCheckedChangeListener(null)
            isChecked = newIsSelectedToDelete
            setOnCheckedChangeListener { _, isChecked ->

                deleteModeCallback(isChecked)
            }

        }

    private fun changeScreenModeNormal() {
        binding.cbIsCompleted.isVisible = true
        binding.cbIsSelectedToDelete.isVisible = false

        renderIsCompleted(item.isCompleted)
        setupClicksModeNormal()
    }

    private fun setupClicksModeNormal() {

        binding.clTaskItem.setOnClickListener { callbacks.editSubTaskForm(item.id) }
        binding.clTaskItem.setOnLongClickListener {
            callbacks.addSubTaskToDeleteList(item.id)
            true
        }
        renderCheckBoxIsCompletedColor()
    }

    private fun renderCheckBoxIsCompletedColor(){
        val checkedColor = MaterialColors.getColor(
            binding.cbIsCompleted,
            R.attr.colorTaskCompletedColor
        )

        val uncheckedColor = MaterialColors.getColor(
            binding.cbIsCompleted,
            MaterialR.attr.colorOnSurface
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

    private fun changeScreenModeDelete() {

        binding.cbIsCompleted.isVisible = false
        binding.cbIsSelectedToDelete.isVisible = true

        applyItemState(false)
        renderIsSelectedToDelete(item.isSelectedToDelete)
        setupClicksModeDelete()
    }

    private fun setupClicksModeDelete() = with(binding.clTaskItem) {

        setOnClickListener {
            val isChecked = !binding.cbIsSelectedToDelete.isChecked
            deleteModeCallback(isChecked)
        }

        setOnLongClickListener {
            true
        }
    }

    private fun deleteModeCallback(isChecked: Boolean) {
        if (isChecked) {
            callbacks.addSubTaskToDeleteList(item.id)
        } else {
            callbacks.removeSubTaskToDeleteList(item.id)
        }
    }

    private fun applyItemState(isCompleted: Boolean) = with(binding) {
        var attrOnBackground: Int
        var attrBackground: Int
        var textFlags: Int

        if (isCompleted && screenMode == ScreenMode.NORMAL) {
            textFlags = tvTaskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            attrOnBackground = R.attr.colorTaskCompletedColor
            attrBackground = R.attr.colorTaskCompletedBackground
        } else {
            textFlags = tvTaskName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            attrOnBackground = MaterialR.attr.colorOnSurface
            attrBackground = R.attr.cardItemsBackgroundColor
        }

        val colorOnBackground =
            MaterialColors.getColor(itemView.context, attrOnBackground, Color.BLACK)
        val colorBackground =
            MaterialColors.getColor(itemView.context, attrBackground, Color.BLACK)

        tvTaskName.apply {
            paintFlags = textFlags
            setTextColor(colorOnBackground)
        }
        clTaskItem.backgroundTintList = ColorStateList.valueOf(colorBackground)
    }

    fun updateItem(newItem: SubTaskUI){
        item = newItem
    }
}