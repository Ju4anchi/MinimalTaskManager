package com.myapplication.data.local

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY sortOrder ASC")
    fun getAll(): LiveData<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE localId = :id")
    suspend fun getById(id: Int): TaskEntity?

    @Query("SELECT * FROM tasks WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getByRemoteId(remoteId: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: TaskEntity): Long

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("UPDATE tasks SET remoteId = :remoteId WHERE localId = :localId")
    suspend fun updateRemoteId(localId: Int, remoteId: String)


    @Query("DELETE FROM tasks")
    suspend fun clear()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<TaskEntity>)

    @Transaction
    suspend fun replaceAll(tasks: List<TaskEntity>) {
        clear()
        insertAll(tasks)
    }
}
