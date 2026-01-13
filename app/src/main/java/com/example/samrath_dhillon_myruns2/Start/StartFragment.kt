package com.example.samrath_dhillon_myruns2.Start

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import com.example.samrath_dhillon_myruns2.ExerciseEntryViewModel
import com.example.samrath_dhillon_myruns2.ExerciseEntryViewModelFactory
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntry
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntryDatabase
import com.example.samrath_dhillon_myruns2.R
import com.example.samrath_dhillon_myruns2.Repository.ExerciseEntryRepository
import com.example.samrath_dhillon_myruns2.Util
import com.google.android.gms.maps.model.LatLng

class StartFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        lateinit var selectedInputType:String

        var sharedPreferences = context?.getSharedPreferences("SETTINGS_PREFERENCE",Context.MODE_PRIVATE)
        var preferedUnits = sharedPreferences?.getString("unitPreference", context?.getString(R.string.defaultValue))


        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_start,container,false)

        //Database
        val database = ExerciseEntryDatabase.getInstance(requireActivity())
        val exerciseEntryDatabaseDao = database.exerciseEntryDatabaseDao
        val exerciseEntryRepository = ExerciseEntryRepository(exerciseEntryDatabaseDao)
        val exerciseEntryViewModelFactory = ExerciseEntryViewModelFactory(exerciseEntryRepository)
        val exerciseEntryViewModel = ViewModelProvider(requireActivity(),
            exerciseEntryViewModelFactory).get(ExerciseEntryViewModel::class.java)

        //Start Manual/Map activity and listen for result from that activity
        val resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
                result->
            if(result.resultCode == Activity.RESULT_OK){
                val intent = result.data
                val bundle = intent?.extras
                if(bundle!=null){

                    val exerciseEntry = ExerciseEntry()
                    val pathPoints:ArrayList<LatLng> = bundle.getParcelableArrayList(Util.PATH_POINTS_KEY)!!
                    val jsonPathPoints = Util.latLngListToJson(pathPoints)

                    exerciseEntry.activityType = bundle.getString(Util.ACTIVITY_TYPE_KEY).toString()
                    var distance = bundle.getFloat(Util.DISTANCE_KEY)
                    exerciseEntry.duration = bundle.getFloat(Util.DURATION_KEY)
                    exerciseEntry.inputType = bundle.getString(Util.INPUT_TYPE).toString()
                    exerciseEntry.dateTime = bundle.getLong(Util.DATE_TIME_KEY)
                    exerciseEntry.calories = bundle.getInt(Util.CALORIES_KEY)
                    exerciseEntry.heartRate = bundle.getInt(Util.HEART_RATE)
                    exerciseEntry.comment = bundle.getString(Util.COMMENT_KEY).toString()
                    exerciseEntry.locations = jsonPathPoints

                    //If user has different unit preferences convert
                    if(preferedUnits != context?.getString(R.string.defaultValue)){
                        exerciseEntry.distance = Util.mileToKilo(distance)
                    }else{
                        exerciseEntry.distance = distance
                    }
                    exerciseEntryViewModel.insert(exerciseEntry)
                }
            }
        }

        //Views
        val inputSpinner = view.findViewById<Spinner>(R.id.inputSpinner)
        val activitySpinner = view.findViewById<Spinner>(R.id.activitySpinner)
        val startButton = view.findViewById<Button>(R.id.startButton)

    // Create an ArrayAdapter using the string array and a default spinner layout.
        ArrayAdapter.createFromResource(
            requireActivity(),
            R.array.inputType,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            // Apply the adapter to the spinner.
            inputSpinner.adapter = adapter
        }
        ArrayAdapter.createFromResource(
            requireActivity(),
            R.array.activityType,
            android.R.layout.simple_spinner_item
        ).also{adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            activitySpinner.adapter = adapter
        }


//        Create new activity after clicking START
        startButton.setOnClickListener(){
//            Get the selected input type
            val activityType = activitySpinner.getSelectedItem().toString()
            selectedInputType = inputSpinner.selectedItem.toString()
            when(selectedInputType){
                "Manual Entry"->{
                    val intent = Intent(requireActivity(), ManualInputActivity()::class.java)
                    intent.putExtra("INPUT_TYPE",selectedInputType)
                    intent.putExtra("ACTIVITY_TYPE",activityType)
                    resultLauncher.launch(intent)
                }
                "GPS"->{
                    val intent = Intent(requireActivity(), MapActivity()::class.java)
                    intent.putExtra("INPUT_TYPE",selectedInputType)
                    intent.putExtra("ACTIVITY_TYPE",activityType)
                    resultLauncher.launch(intent)
                }
                "Automatic"->{
                    val intent = Intent(requireActivity(), MapActivity()::class.java)
                    intent.putExtra("INPUT_TYPE",selectedInputType)
                    intent.putExtra("ACTIVITY_TYPE",activityType)
                    resultLauncher.launch(intent)
                }

            }
        }

        return view
    }
}