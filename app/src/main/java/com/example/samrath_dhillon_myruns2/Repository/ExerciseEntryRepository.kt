package com.example.samrath_dhillon_myruns2.Repository

import com.example.samrath_dhillon_myruns2.Model.ExerciseEntry
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntryDatabaseDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ExerciseEntryRepository(private val exerciseEntryDatabaseDao: ExerciseEntryDatabaseDao) {
    val exerciseEntries: Flow<List<ExerciseEntry>> = exerciseEntryDatabaseDao.getAllEntries()

    fun insert(exerciseEntry: ExerciseEntry){
        CoroutineScope(IO).launch {
            exerciseEntryDatabaseDao.insert(exerciseEntry)
        }
    }

    fun deleteById(key: Long){
        CoroutineScope(IO).launch {
            exerciseEntryDatabaseDao.deleteById(key)
        }
    }
    fun deleteAll(){
        CoroutineScope(IO).launch {
            exerciseEntryDatabaseDao.deleteAll()
        }
    }

}