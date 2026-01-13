package com.example.samrath_dhillon_myruns2

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntry
import com.example.samrath_dhillon_myruns2.Repository.ExerciseEntryRepository
import java.lang.IllegalArgumentException

class ExerciseEntryViewModel(private val repository: ExerciseEntryRepository) : ViewModel(){

    val exerciseEntriesLiveData: LiveData<List<ExerciseEntry>> = repository.exerciseEntries.asLiveData()

    fun insert(exerciseEntry: ExerciseEntry){
        repository.insert(exerciseEntry)
    }
    fun deleteById(key:Long){
        var exerciseEntriesList = exerciseEntriesLiveData.value
        if(exerciseEntriesList!=null && exerciseEntriesList.size > 0){
            repository.deleteById(key)
        }
        repository.deleteById(key)
    }
    fun deleteAll(){
        var exerciseEntriesList = exerciseEntriesLiveData.value
        if(exerciseEntriesList!!.isNotEmpty()){
            repository.deleteAll()
            println("xd:Hello here")
        }
//        repository.deleteAll()
    }
}

class ExerciseEntryViewModelFactory(private val repository: ExerciseEntryRepository):ViewModelProvider.Factory{
    override fun<T: ViewModel> create(modelClass: Class<T>) : T{ //create() creates a new instance of the modelClass, which is CommentViewModel in this case.
        if(modelClass.isAssignableFrom(ExerciseEntryViewModel::class.java))
            return ExerciseEntryViewModel(repository) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }

}