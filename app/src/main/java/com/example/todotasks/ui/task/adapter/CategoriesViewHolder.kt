package com.example.todotasks.ui.task.adapter

import android.view.View
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.todotasks.R
import com.google.android.material.R as MaterialR
import com.example.todotasks.databinding.ItemCategoryBinding
import com.example.todotasks.ui.model.TypeCategoryUI
import com.google.android.material.color.MaterialColors

class CategoriesViewHolder(view: View) : RecyclerView.ViewHolder(view) {

    private val binding = ItemCategoryBinding.bind(view)
    private lateinit var item: TypeCategoryUI.CategoryItem

    fun render(
        item: TypeCategoryUI.CategoryItem,
        popupCategoryCallbacks: PopupCategoryCallbacks,
        itemSelected: (Long, Int) -> Unit
    ) = with(binding) {

        this@CategoriesViewHolder.item = item

        setUi()
        setListeners(popupCategoryCallbacks, itemSelected)

    }

    private fun setUi() = with(binding) {

        applyItemColor(item.selected)
        tvTaskCategory.text = item.category.name
    }

    private fun applyItemColor(isSelected: Boolean) {

        val view = binding.cvCategory

        val textAttrColor =
            if (isSelected) MaterialR.attr.colorOnPrimaryContainer else R.attr.colorItemUnselectedColor
        val backgroundAttrColor =
            if (isSelected) MaterialR.attr.colorPrimaryContainer else R.attr.colorItemUnselectedBackgroundColor

        val textColor = MaterialColors.getColor(
            view,
            textAttrColor
        )
        val backgroundColor = MaterialColors.getColor(
            view,
            backgroundAttrColor
        )

        binding.tvTaskCategory.setTextColor(textColor)
        binding.cvCategory.setCardBackgroundColor(backgroundColor)


    }

    private fun setListeners(
        popupCategoryCallbacks: PopupCategoryCallbacks,
        itemSelected: (Long, Int) -> Unit
    ) =
        with(binding) {

            cvCategory.setOnClickListener {
                val position = adapterPosition
                itemSelected(item.category.id, position)
            }

            if (layoutPosition != 0) {
                cvCategory.setOnLongClickListener {
                    setCategoryOnLongClickListener(
                        cvCategory,
                        popupCategoryCallbacks
                    )
                }
            } else {
                cvCategory.setOnLongClickListener(null)
            }
        }

    private fun setCategoryOnLongClickListener(
        cvCategory: CardView,
        popupCategoryCallbacks: PopupCategoryCallbacks
    ): Boolean {
        PopupMenuCategory(binding.root.context)
            .show(cvCategory, popupCategoryCallbacks, item.category)
        return true
    }
}