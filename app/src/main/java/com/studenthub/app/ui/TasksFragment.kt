package com.studenthub.app.ui

import android.view.View
import com.google.android.material.snackbar.Snackbar
import com.studenthub.app.R
import com.studenthub.app.data.Task
import com.studenthub.app.databinding.DialogTaskBinding
import com.studenthub.app.util.formatDateTime
import com.studenthub.app.util.pickDateTime

/**
 * Tasks screen (member 4).
 * - Add / edit a task with a title, a priority and an optional due date.
 * - Tick a task to mark it done; open tasks with a past due date are marked "Overdue".
 * - Tasks with a due date get a reminder from the shared notification system.
 * - Deleting shows a Snackbar with Undo.
 */
class TasksFragment : ListFragment() {
    override val screenTitle = "Tasks"
    override val emptyText = "No tasks yet. Tap + to add one."
    private var tasks = emptyList<Task>()
    private val priorityNames = listOf("Low", "Medium", "High")
    private val priorityIds = listOf(R.id.rbLow, R.id.rbMed, R.id.rbHigh)

    override fun observe() {
        vm.tasks.observe(viewLifecycleOwner) { list ->
            tasks = list
            show(list.map { t -> CardItem(t.id, t.title, subtitleOf(t), done = t.done) })
        }
    }

    /** e.g. "Priority: High  |  Due Tue, 1 Dec 2026 09:00 AM  |  Overdue" */
    private fun subtitleOf(t: Task): String {
        val parts = mutableListOf("Priority: ${priorityNames[t.priority]}")
        t.dueDate?.let { due ->
            parts += "Due ${formatDateTime(due)}"
            if (!t.done && due < System.currentTimeMillis()) parts += "Overdue"
        }
        return parts.joinToString("  |  ")
    }

    override fun onAdd() = showDialog(null)
    override fun onItemClick(id: Int) = showDialog(tasks.firstOrNull { it.id == id })
    override fun onToggle(id: Int) {
        tasks.firstOrNull { it.id == id }?.let { vm.toggleTask(it) }
    }

    override fun onDelete(id: Int) {
        val task = tasks.firstOrNull { it.id == id } ?: return
        vm.deleteTask(task)
        Snackbar.make(b.root, "Task deleted", Snackbar.LENGTH_LONG)
            .setAnchorView(b.fab)
            .setAction("Undo") { vm.restoreTask(task) }
            .show()
    }

    private fun showDialog(existing: Task?) {
        val d = DialogTaskBinding.inflate(layoutInflater)
        var due: Long? = existing?.dueDate
        existing?.let {
            d.title.setText(it.title)
            d.priorityGroup.check(priorityIds[it.priority])
        }

        fun refreshDue() {
            d.btnDue.text = due?.let { formatDateTime(it) } ?: "Pick date & time"
            d.btnClearDue.visibility = if (due == null) View.GONE else View.VISIBLE
        }
        refreshDue()
        d.btnDue.setOnClickListener { requireContext().pickDateTime { due = it; refreshDue() } }
        d.btnClearDue.setOnClickListener { due = null; refreshDue() }

        formDialog(if (existing == null) "New task" else "Edit task", d.root) {
            val title = d.title.text.toString().trim()
            val priority = priorityIds.indexOf(d.priorityGroup.checkedRadioButtonId).coerceAtLeast(0)
            if (title.isBlank()) {
                toast("Enter a task")
                false
            } else {
                if (existing == null) vm.addTask(title, priority, due)
                else vm.updateTask(existing.copy(title = title, priority = priority, dueDate = due))
                true
            }
        }
    }
}
