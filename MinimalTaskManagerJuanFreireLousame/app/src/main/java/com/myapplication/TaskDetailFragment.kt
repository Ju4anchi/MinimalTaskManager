package com.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.appbar.MaterialToolbar
import com.myapplication.databinding.FragmentTaskDetailBinding
import com.myapplication.domain.Task

class TaskDetailFragment : Fragment() {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private val args: TaskDetailFragmentArgs by navArgs()

    private var currentTask: Task? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observar la tarea desde la lista
        viewModel.tasks.observe(viewLifecycleOwner) { list ->
            val task = list.firstOrNull { it.localId == args.taskId }
            currentTask = task
            if (task != null) {
                binding.task = task
            }
        }

        // ===== MaterialToolbar (app-level) =====
        val toolbar =
            requireActivity().findViewById<MaterialToolbar>(R.id.topAppBar)

        // Limpiar posibles menús anteriores
        toolbar.menu.clear()

        // Inflar menú de detalle
        toolbar.inflateMenu(R.menu.menu_task_detail)

        // Gestionar acciones
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {

                R.id.action_edit -> {
                    val action =
                        TaskDetailFragmentDirections
                            .actionTaskDetailFragmentToTaskFormFragment(
                                taskId = args.taskId
                            )
                    findNavController().navigate(action)
                    true
                }

                R.id.action_delete -> {
                    currentTask?.let { viewModel.deleteTask(it) }
                    findNavController().navigateUp()
                    true
                }

                else -> false
            }
        }
    }

    override fun onDestroyView() {
        // Limpiar menú al salir del fragment
        val toolbar =
            requireActivity().findViewById<MaterialToolbar>(R.id.topAppBar)
        toolbar.menu.clear()

        _binding = null
        super.onDestroyView()
    }
}
