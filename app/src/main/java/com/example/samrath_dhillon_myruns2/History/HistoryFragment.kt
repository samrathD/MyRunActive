package com.example.samrath_dhillon_myruns2.History

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntry
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntryDatabase
import com.example.samrath_dhillon_myruns2.R
import com.example.samrath_dhillon_myruns2.Repository.ExerciseEntryRepository
import com.example.samrath_dhillon_myruns2.ExerciseEntryViewModel
import com.example.samrath_dhillon_myruns2.ExerciseEntryViewModelFactory
import kotlin.collections.ArrayList

class HistoryFragment : Fragment() {
    private lateinit var exerciseEntryViewModel: ExerciseEntryViewModel
    private lateinit var historyAdapter: MyHistoryAdapter
    private val arrayList: ArrayList<ExerciseEntry> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_history, container, false)
        val listView = view.findViewById<ListView>(R.id.list)

        // Database and ViewModel setup
        val database = ExerciseEntryDatabase.getInstance(requireActivity())
        val exerciseEntryDatabaseDao = database.exerciseEntryDatabaseDao
        val exerciseEntryRepository = ExerciseEntryRepository(exerciseEntryDatabaseDao)
        val exerciseEntryViewModelFactory = ExerciseEntryViewModelFactory(exerciseEntryRepository)

        exerciseEntryViewModel = ViewModelProvider(requireActivity(),
            exerciseEntryViewModelFactory).get(ExerciseEntryViewModel::class.java)

        historyAdapter = MyHistoryAdapter(requireActivity(), arrayList)
        listView.adapter = historyAdapter


        exerciseEntryViewModel.exerciseEntriesLiveData.observe(viewLifecycleOwner, Observer {
            historyAdapter.replace(it)
            historyAdapter.notifyDataSetChanged()
        })

        return view
    }

    override fun onResume() {
        super.onResume()
        historyAdapter.notifyDataSetChanged()
    }
}
