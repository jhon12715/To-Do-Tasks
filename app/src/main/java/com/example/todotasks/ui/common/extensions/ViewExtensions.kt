package com.example.todotasks.ui.common.extensions

import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat

/**
 * Project: To Do Tasks
 * Created by: Jhon
 */

fun View.hideKeyboard() {
    val inputMethodManager = ContextCompat.getSystemService(context, InputMethodManager::class.java)
    inputMethodManager!!.hideSoftInputFromWindow(windowToken, 0)
}