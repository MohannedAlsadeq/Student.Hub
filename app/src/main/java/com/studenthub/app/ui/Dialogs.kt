package com.studenthub.app.ui

import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder

fun Fragment.toast(message: String) =
    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

/**
 * Shows a Save/Cancel dialog. onSave returns true to close it, false to keep it open.
 * Optional third button (e.g. "Share"): it runs [onNeutral] and keeps the dialog open.
 * The new parameters have defaults, so existing calls do not change.
 */
fun Fragment.formDialog(
    title: String,
    content: View,
    neutralText: String? = null,
    onNeutral: (() -> Unit)? = null,
    onSave: () -> Boolean
) {
    val dialog = MaterialAlertDialogBuilder(requireContext())
        .setTitle(title)
        .setView(content)
        .setPositiveButton("Save", null)
        .setNegativeButton("Cancel", null)
        .apply { if (neutralText != null) setNeutralButton(neutralText, null) }
        .create()
    dialog.setOnShowListener {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (onSave()) dialog.dismiss()
        }
        if (onNeutral != null) {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.setOnClickListener { onNeutral() }
        }
    }
    dialog.show()
}
