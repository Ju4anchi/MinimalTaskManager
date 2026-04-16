package com.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.fragment.app.activityViewModels
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.chip.Chip
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.myapplication.domain.Task
import java.time.LocalDate
import java.time.ZoneId
import com.myapplication.R


class TaskBottomSheetFragment : BottomSheetDialogFragment() {

    //Estado interno
    private enum class Mode { VIEW, EDIT }
    private var mode = Mode.VIEW

    private val viewModel: TaskViewModel by activityViewModels()

    private val taskId: Int by lazy {
        requireArguments().getInt(ARG_TASK_ID)
    }

    private var currentTask: Task? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_task_bottom_sheet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //Toolbar
        val toolbar = view.findViewById<MaterialToolbar>(R.id.bottomSheetToolbar)
        setupToolbar(toolbar)

        //VIEW
        val textTitle = view.findViewById<TextView>(R.id.textTitle)
        val textDescription = view.findViewById<TextView>(R.id.textDescription)
        val textDueDate = view.findViewById<TextView>(R.id.textDueDate)
        val chipCategory = view.findViewById<Chip>(R.id.chipCategory)
        val chipStatus = view.findViewById<Chip>(R.id.chipStatus)

        //EDIT
        val editTitle = view.findViewById<TextInputEditText>(R.id.editTitle)
        val editDescription = view.findViewById<TextInputEditText>(R.id.editDescription)
        val editDueDate = view.findViewById<TextInputEditText>(R.id.editDueDate)
        val autoCategory = view.findViewById<MaterialAutoCompleteTextView>(R.id.autoCategory)
        val checkDone = view.findViewById<MaterialCheckBox>(R.id.checkDone)

        //Categorías
        autoCategory.setAdapter(
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_list_item_1,
                Category.entries.map { it.name }
            )
        )

        //DatePicker
        editDueDate.setOnClickListener {
            val picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.select_due_date)
                .build()

            picker.addOnPositiveButtonClickListener { millis ->
                val date = LocalDate.ofInstant(
                    java.time.Instant.ofEpochMilli(millis),
                    ZoneId.systemDefault()
                )
                editDueDate.setText(date.toString())
            }

            picker.show(parentFragmentManager, "DATE_PICKER")
        }

        //Observamos la tarea
        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            val task = tasks.firstOrNull { it.localId == taskId } ?: return@observe
            currentTask = task

            //VIEW
            textTitle.text = task.title
            textDescription.text = task.description
            textDueDate.text = getString(R.string.label_due_date, task.dueDate.toString())
            chipCategory.text = task.category.name
            chipStatus.text =
                if (task.done) getString(R.string.status_done)
                else getString(R.string.status_pending)

            //EDIT
            editTitle.setText(task.title)
            editDescription.setText(task.description)
            editDueDate.setText(task.dueDate.toString())
            autoCategory.setText(task.category.name, false)
            checkDone.isChecked = task.done
        }
    }

    override fun onStart() {
        super.onStart()

        val bottomSheet =
            dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)

                ?: return

        bottomSheet.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        BottomSheetBehavior.from(bottomSheet).apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
        }
    }

    //Toolbar
    private fun setupToolbar(toolbar: MaterialToolbar) {
        toolbar.menu.clear()

        when (mode) {
            Mode.VIEW -> toolbar.inflateMenu(R.menu.menu_bottom_sheet_view)
            Mode.EDIT -> toolbar.inflateMenu(R.menu.menu_bottom_sheet_edit)
        }

        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_edit -> {
                    mode = Mode.EDIT
                    setupToolbar(toolbar)
                    switchToEditMode()
                    true
                }

                R.id.action_save -> {
                    saveChanges()
                    dismiss()
                    true
                }

                else -> false
            }
        }
    }

    //Cambiar a modo edición
    private fun switchToEditMode() {
        view?.apply {
            // VIEW -> GONE
            findViewById<View>(R.id.textTitle).visibility = View.GONE
            findViewById<View>(R.id.textDescription).visibility = View.GONE
            findViewById<View>(R.id.textDueDate).visibility = View.GONE
            findViewById<View>(R.id.layoutViewChips).visibility = View.GONE

            // EDIT -> VISIBLE
            findViewById<View>(R.id.layoutEditTitle).visibility = View.VISIBLE
            findViewById<View>(R.id.layoutEditDescription).visibility = View.VISIBLE
            findViewById<View>(R.id.layoutEditDate).visibility = View.VISIBLE
            findViewById<View>(R.id.layoutEditCategory).visibility = View.VISIBLE
            findViewById<View>(R.id.checkDone).visibility = View.VISIBLE
        }
    }

    // Guardar

    private fun saveChanges() {
        val v = view ?: return
        val task = currentTask ?: return

        val updatedTask = task.copy(
            title = v.findViewById<TextInputEditText>(R.id.editTitle).text.toString(),
            description = v.findViewById<TextInputEditText>(R.id.editDescription).text.toString(),
            dueDate = LocalDate.parse(
                v.findViewById<TextInputEditText>(R.id.editDueDate).text.toString()
            ),
            category = Category.valueOf(
                v.findViewById<MaterialAutoCompleteTextView>(R.id.autoCategory).text.toString()
            ),
            done = v.findViewById<MaterialCheckBox>(R.id.checkDone).isChecked
        )

        viewModel.upsertTask(updatedTask)
    }

    companion object {
        private const val ARG_TASK_ID = "task_id"

        fun newInstance(taskId: Int): TaskBottomSheetFragment {
            val fragment = TaskBottomSheetFragment()
            fragment.arguments = Bundle().apply {
                putInt(ARG_TASK_ID, taskId)
            }
            return fragment
        }
    }
}
