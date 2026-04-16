package com.myapplication

import android.os.Bundle
import android.view.*
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.datepicker.MaterialDatePicker
import com.myapplication.databinding.FragmentTaskFormBinding
import com.myapplication.domain.Task
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.ZoneId

class TaskFormFragment : Fragment() {

    private var _binding: FragmentTaskFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private val args: TaskFormFragmentArgs by navArgs()

    private var isEditMode = false
    private var taskId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Dropdown categorías
        val categories = Category.entries.map { it.name }
        binding.autoCategory.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, categories)
        )

        taskId = args.taskId
        isEditMode = taskId != -1

        if (isEditMode) {
            // Cargamos desde la lista observable
            viewModel.tasks.observe(viewLifecycleOwner) { list ->
                val task = list.firstOrNull { it.localId == taskId } ?: return@observe
                binding.task = task
                binding.editDueDate.setText(task.dueDate.toString())
                binding.autoCategory.setText(task.category.name, false)
                binding.checkDone.isChecked = task.done
            }
        } else {
            // Nuevo objeto de dominio (no Entity)
            val now = LocalDate.now()
            binding.task = Task(
                localId = 0,
                title = "",
                description = "",
                dueDate = now,
                category = Category.WORK,
                done = false,
                sortOrder = 0
            )
            binding.editDueDate.setText(now.toString())
            binding.autoCategory.setText(Category.WORK.name, false)
            binding.checkDone.isChecked = false
        }

        binding.btnSave.setOnClickListener { saveTask() }
        binding.editDueDate.setOnClickListener {
            showDatePicker()
        }


    }

    private fun saveTask() {
        val title = binding.editTitle.text.toString()
        val description = binding.editDescription.text.toString()
        val dueDateStr = binding.editDueDate.text.toString()
        val categoryStr = binding.autoCategory.text.toString()
        val isDone = binding.checkDone.isChecked

        if (title.isBlank() || dueDateStr.isBlank() || categoryStr.isBlank()) {
            return
        }

        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val dueDate = LocalDate.parse(dueDateStr, formatter)
        val category = Category.valueOf(categoryStr)

        val task = Task(
            localId = if (isEditMode) taskId else 0,
            title = title,
            description = description,
            dueDate = dueDate,
            category = category,
            done = isDone,
            sortOrder = 0
        )

        viewModel.upsertTask(task)
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private fun showDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.select_due_date)
            .build()

        picker.addOnPositiveButtonClickListener { selection ->
            val date = LocalDate.ofInstant(
                java.time.Instant.ofEpochMilli(selection),
                ZoneId.systemDefault()
            )
            binding.editDueDate.setText(date.toString())
        }

        picker.show(parentFragmentManager, "DATE_PICKER")
    }

}
