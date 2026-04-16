package com.myapplication

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.myapplication.data.local.TaskDatabase
import com.myapplication.data.remote.RetrofitClient
import com.myapplication.data.repository.TaskRepository
import com.myapplication.domain.Task
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    // UI observa SOLO dominio
    val tasks: LiveData<List<Task>>

    init {
        val dao = TaskDatabase.getInstance(application).taskDao()
        val api = RetrofitClient.api

        repository = TaskRepository(
            taskDao = dao,
            taskApi = api
        )

        tasks = repository.getTasks()


    }

    suspend fun getTaskById(id: Int): Task? = repository.getTaskById(id)

    fun upsertTask(task: Task) {
        viewModelScope.launch {
            runCatching { repository.upsertTask(task) }
                .onFailure { it.printStackTrace() }
        }
    }


    fun addTask(task: Task) = upsertTask(task)
    fun updateTask(task: Task) {
        viewModelScope.launch {
            runCatching { repository.upsertTask(task) }
                .onFailure { it.printStackTrace() }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
}
