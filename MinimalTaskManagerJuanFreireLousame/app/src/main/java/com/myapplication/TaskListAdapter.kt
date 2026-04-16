package com.myapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.myapplication.databinding.ItemHeaderBinding
import com.myapplication.databinding.ItemTaskBinding
import com.myapplication.domain.Task

private const val VIEW_TYPE_HEADER = 0
private const val VIEW_TYPE_TASK = 1

class TaskListAdapter(
    private val onTaskClick: (Task) -> Unit
) : ListAdapter<TaskListItem, RecyclerView.ViewHolder>(DiffCallback) {

    inner class HeaderViewHolder(
        private val binding: ItemHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TaskListItem.Header) {
            binding.textHeader.text = item.category.name
        }
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TaskListItem.TaskItem) {
            val task = item.task
            binding.task = task
            binding.textViewDueDate.text = "Fecha límite: ${task.dueDate}"
            binding.root.setOnClickListener {
                onTaskClick(task)
            }
        }
    }

    override fun getItemViewType(position: Int): Int =
        when (getItem(position)) {
            is TaskListItem.Header -> VIEW_TYPE_HEADER
            is TaskListItem.TaskItem -> VIEW_TYPE_TASK
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_HEADER -> HeaderViewHolder(
                ItemHeaderBinding.inflate(inflater, parent, false)
            )
            VIEW_TYPE_TASK -> TaskViewHolder(
                ItemTaskBinding.inflate(inflater, parent, false)
            )
            else -> error("ViewType desconocido")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is TaskListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is TaskListItem.TaskItem -> (holder as TaskViewHolder).bind(item)
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<TaskListItem>() {

        override fun areItemsTheSame(oldItem: TaskListItem, newItem: TaskListItem): Boolean =
            when {
                oldItem is TaskListItem.Header && newItem is TaskListItem.Header ->
                    oldItem.category == newItem.category

                oldItem is TaskListItem.TaskItem && newItem is TaskListItem.TaskItem ->
                    oldItem.task.localId == newItem.task.localId

                else -> false
            }

        override fun areContentsTheSame(oldItem: TaskListItem, newItem: TaskListItem): Boolean =
            oldItem == newItem
    }
}
