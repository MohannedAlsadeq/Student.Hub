package com.studenthub.app.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import com.google.android.material.snackbar.Snackbar
import com.studenthub.app.data.Idea
import com.studenthub.app.databinding.DialogIdeaBinding

/**
 * Ideas screen (member 4).
 * - Add / edit an idea with a title and details.
 * - "Share" sends the idea to any app (WhatsApp, Gmail, ...) with an implicit Intent.
 * - Deleting shows a Snackbar with Undo.
 */
class IdeasFragment : ListFragment() {
    override val screenTitle = "Ideas"
    override val emptyText = "No ideas yet. Tap + to jot one down."
    private var ideas = emptyList<Idea>()

    override fun observe() {
        vm.ideas.observe(viewLifecycleOwner) { list ->
            ideas = list
            show(list.map { CardItem(it.id, it.title, it.text) })
        }
    }

    override fun onAdd() = showDialog(null)
    override fun onItemClick(id: Int) = showDialog(ideas.firstOrNull { it.id == id })

    override fun onDelete(id: Int) {
        val idea = ideas.firstOrNull { it.id == id } ?: return
        vm.deleteIdea(idea)
        Snackbar.make(b.root, "Idea deleted", Snackbar.LENGTH_LONG)
            .setAnchorView(b.fab)
            .setAction("Undo") { vm.restoreIdea(idea) }
            .show()
    }

    private fun showDialog(existing: Idea?) {
        val d = DialogIdeaBinding.inflate(layoutInflater)
        existing?.let { d.title.setText(it.title); d.details.setText(it.text) }

        formDialog(
            title = if (existing == null) "New idea" else "Edit idea",
            content = d.root,
            neutralText = "Share",
            onNeutral = {
                // Shares what is typed now, even before saving.
                shareIdea(d.title.text.toString().trim(), d.details.text.toString().trim())
            }
        ) {
            val title = d.title.text.toString().trim()
            val text = d.details.text.toString().trim()
            if (title.isBlank()) {
                toast("Enter a title")
                false
            } else {
                if (existing == null) vm.addIdea(title, text)
                else vm.updateIdea(existing.copy(title = title, text = text))
                true
            }
        }
    }

    /** Implicit Intent: Android shows the apps that can receive plain text. */
    private fun shareIdea(title: String, text: String) {
        if (title.isBlank() && text.isBlank()) {
            toast("Write something to share")
            return
        }
        val body = if (text.isBlank()) title else "$title\n\n$text"
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        try {
            startActivity(Intent.createChooser(send, "Share idea"))
        } catch (e: ActivityNotFoundException) {
            toast("No app can share text")
        }
    }
}
