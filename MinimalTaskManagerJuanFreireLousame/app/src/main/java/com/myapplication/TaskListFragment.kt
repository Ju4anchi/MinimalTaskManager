package com.myapplication

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.myapplication.databinding.FragmentTaskListBinding
import com.myapplication.domain.Task

class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private lateinit var adapter: TaskListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TaskListAdapter { task ->
            val bottomSheet = TaskBottomSheetFragment.newInstance(task.localId)
            bottomSheet.show(parentFragmentManager, "TaskBottomSheet")
        }


        binding.recyclerView.adapter = adapter

        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {

            private val deleteBg = ColorDrawable(Color.parseColor("#D32F2F"))
            private val doneBg = ColorDrawable(Color.parseColor("#388E3C"))

            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                val position = viewHolder.adapterPosition
                if (position == RecyclerView.NO_POSITION) return makeMovementFlags(0, 0)

                val item = adapter.currentList.getOrNull(position)

                return if (item is TaskListItem.Header) {
                    makeMovementFlags(0, 0)
                } else {
                    makeMovementFlags(
                        ItemTouchHelper.UP or ItemTouchHelper.DOWN,
                        ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
                    )
                }
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPos = viewHolder.adapterPosition
                val toPos = target.adapterPosition
                if (fromPos == RecyclerView.NO_POSITION || toPos == RecyclerView.NO_POSITION) return false

                val current = adapter.currentList

                if (current.getOrNull(toPos) is TaskListItem.Header) return false

                val fromItem = current.getOrNull(fromPos) as? TaskListItem.TaskItem ?: return false
                val toItem = current.getOrNull(toPos) as? TaskListItem.TaskItem ?: return false

                if (fromItem.task.category != toItem.task.category) return false

                adapter.notifyItemMoved(fromPos, toPos)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (position == RecyclerView.NO_POSITION) return

                val item = adapter.currentList.getOrNull(position)
                if (item is TaskListItem.TaskItem) {
                    val task = item.task
                    when (direction) {
                        ItemTouchHelper.LEFT -> viewModel.deleteTask(task)
                        ItemTouchHelper.RIGHT -> viewModel.updateTask(task.copy(done = !task.done))
                    }
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val position = viewHolder.adapterPosition
                if (position == RecyclerView.NO_POSITION) {
                    super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                    return
                }

                val item = adapter.currentList.getOrNull(position)
                if (item is TaskListItem.Header) {
                    super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                    return
                }

                val itemView = viewHolder.itemView
                val background = if (dX > 0) doneBg else deleteBg
                val icon = if (dX > 0) {
                    ContextCompat.getDrawable(requireContext(), R.drawable.baseline_check_24)
                } else {
                    ContextCompat.getDrawable(requireContext(), R.drawable.baseline_delete_24)
                }

                if (dX > 0) {
                    background.setBounds(itemView.left, itemView.top, itemView.left + dX.toInt(), itemView.bottom)
                } else if (dX < 0) {
                    background.setBounds(itemView.right + dX.toInt(), itemView.top, itemView.right, itemView.bottom)
                } else {
                    background.setBounds(0, 0, 0, 0)
                }

                background.draw(c)

                icon?.let {
                    it.setTint(Color.WHITE)
                    val iconTop = itemView.top + (itemView.height - it.intrinsicHeight) / 2
                    val iconBottom = iconTop + it.intrinsicHeight
                    val margin = (itemView.height - it.intrinsicHeight) / 2

                    val iconLeft: Int
                    val iconRight: Int

                    if (dX > 0) {
                        iconLeft = itemView.left + margin
                        iconRight = iconLeft + it.intrinsicWidth
                    } else {
                        iconRight = itemView.right - margin
                        iconLeft = iconRight - it.intrinsicWidth
                    }

                    it.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                    it.draw(c)
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }

        ItemTouchHelper(itemTouchHelperCallback)
            .attachToRecyclerView(binding.recyclerView)

        //observar tasks (domain)
        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            val listItems = buildGroupedList(tasks)
            adapter.submitList(listItems)
            binding.textEmpty.visibility = if (listItems.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAdd.setOnClickListener {
            val action = TaskListFragmentDirections
                .actionTaskListFragmentToTaskFormFragment(-1)
            findNavController().navigate(action)
        }
    }

    private fun buildGroupedList(tasks: List<Task>): List<TaskListItem> {
        if (tasks.isEmpty()) return emptyList()

        return tasks
            .sortedWith(compareBy<Task> { it.category.name }.thenBy { it.dueDate })
            .groupBy { it.category }
            .flatMap { (category, categoryTasks) ->
                listOf(TaskListItem.Header(category)) +
                        categoryTasks.map { TaskListItem.TaskItem(it) }
            }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
