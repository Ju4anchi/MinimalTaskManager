package com.myapplication.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.myapplication.data.local.TaskDao
import com.myapplication.data.mapper.toDomain
import com.myapplication.data.mapper.toDto
import com.myapplication.data.mapper.toEntity
import com.myapplication.data.remote.TaskApiService
import com.myapplication.domain.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskRepository(
    private val taskDao: TaskDao,
    private val taskApi: TaskApiService
) {

    private var refreshed = false

    fun getTasks(): LiveData<List<Task>> =
        taskDao.getAll().map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun refreshFromRemoteOnce() = withContext(Dispatchers.IO) {
        //Room es la Fuente de datos
    }

    suspend fun upsertTask(task: Task) = withContext(Dispatchers.IO) {

        val existingRemoteId = if (task.localId != 0) {
            taskDao.getById(task.localId)?.remoteId
        } else null

        val insertedRowId = taskDao.upsert(
            task.toEntity(remoteId = existingRemoteId)
        )

        val effectiveLocalId =
            if (task.localId != 0) task.localId else insertedRowId.toInt()

        val entity = taskDao.getById(effectiveLocalId) ?: return@withContext

        try {
            if (entity.remoteId == null) {
                val created = taskApi.createTask(entity.toDto())
                taskDao.updateRemoteId(
                    localId = entity.localId,
                    remoteId = created.id!!
                )
            } else {
                taskApi.updateTask(entity.remoteId, entity.toDto())
            }
        } catch (e: Exception) {
            //Aun que la API falle la app sigue funcionando
            e.printStackTrace()
        }
    }


    suspend fun deleteTask(task: Task) = withContext(Dispatchers.IO) {

        val entity = taskDao.getById(task.localId) ?: return@withContext

        taskDao.delete(entity)

        entity.remoteId?.let { remoteId ->
            try {
                taskApi.deleteTask(remoteId)
            } catch (e: retrofit2.HttpException) {
                if (e.code() != 404) throw e
            }
        }

    }

    suspend fun getTaskById(id: Int): Task? = withContext(Dispatchers.IO) {
        taskDao.getById(id)?.toDomain()
    }
}
