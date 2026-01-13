package com.example.samrath_dhillon_myruns2.Start

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.samrath_dhillon_myruns2.ExerciseEntryViewModel
import com.example.samrath_dhillon_myruns2.ExerciseEntryViewModelFactory
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntry
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntryDatabase
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntryDatabaseDao
import com.example.samrath_dhillon_myruns2.R
import com.example.samrath_dhillon_myruns2.Repository.ExerciseEntryRepository
import com.example.samrath_dhillon_myruns2.Util
import org.w3c.dom.Comment
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.time.Duration

class DisplayEntryActivity : AppCompatActivity() {
    private var id:Long = 0L
    private val dateTimeFormat = SimpleDateFormat("hh:mm MMM dd yyyy", Locale.getDefault())
    private lateinit var deleteBtn: Button
    private lateinit var inputTypeView: TextView
    private lateinit var activityTypeView: TextView
    private lateinit var dateTimeView: TextView
    private lateinit var durationView: TextView
    private lateinit var distanceView: TextView
    private lateinit var caloriesView: TextView
    private lateinit var heartRateView: TextView
    private lateinit var commentView: TextView

    private lateinit var units: String
    private lateinit var database: ExerciseEntryDatabase
    private lateinit var exerciseEntryDatabaseDao: ExerciseEntryDatabaseDao
    private lateinit var exerciseEntryRepository: ExerciseEntryRepository
    private lateinit var exerciseEntryViewModelFactory: ExerciseEntryViewModelFactory
    private lateinit var exerciseEntryViewModel: ExerciseEntryViewModel
    private lateinit var exerciseEntry: ExerciseEntry

    private var distance:Float = 0F
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_display_entry)

        val extras = intent.extras
        if(extras!=null){
            id = extras.getLong("ID")
        }

        deleteBtn = findViewById(R.id.deleteById)

        //Views
        inputTypeView = findViewById(R.id.inputType)
        activityTypeView = findViewById(R.id.activityType)
        dateTimeView = findViewById(R.id.dateTime)
        durationView = findViewById(R.id.duration)
        distanceView = findViewById(R.id.distance)
        caloriesView = findViewById(R.id.calories)
        heartRateView = findViewById(R.id.heartRate)
        commentView = findViewById(R.id.comment)

        //Database
        database = ExerciseEntryDatabase.getInstance(this)
        exerciseEntryDatabaseDao = database.exerciseEntryDatabaseDao
        exerciseEntryRepository = ExerciseEntryRepository(exerciseEntryDatabaseDao)
        exerciseEntryViewModelFactory = ExerciseEntryViewModelFactory(exerciseEntryRepository)
        exerciseEntryViewModel = ViewModelProvider(this,
            exerciseEntryViewModelFactory).get(ExerciseEntryViewModel::class.java)


        exerciseEntryViewModel.exerciseEntriesLiveData.observe(this, Observer {
            val exerciseEntry = it.find { entry-> entry.id == id }
            val sharedPref = getSharedPreferences("SETTINGS_PREFERENCE",
                Context.MODE_PRIVATE
            )
            val preferendUnits = sharedPref.getString("unitPreference",getString(R.string.defaultValue))

            if(exerciseEntry!=null) {
                distance = exerciseEntry?.distance!!
                val duration = exerciseEntry?.duration
                val durationMin = duration?.toInt()
                val durationSeconds = ((duration?.minus(durationMin!!))?.times(60))?.toInt()

                if (preferendUnits != getString(R.string.defaultValue)) {
                    distance = Util.kiloToMile(distance)
                    units = "Miles"
                } else {
                    units = "Kilometers"
                }
                val timeStamp = exerciseEntry?.dateTime
                val formattedDateTime = dateTimeFormat.format(timeStamp)

                inputTypeView.text = exerciseEntry?.inputType
                activityTypeView.text = exerciseEntry?.activityType
                dateTimeView.text = "$formattedDateTime"
                durationView.text = " ${durationMin}min ${durationSeconds}secs"
                distanceView.text = "${distance} ${units}"
                caloriesView.text = "${exerciseEntry?.calories.toString()} cals"
                heartRateView.text = "${exerciseEntry?.heartRate.toString()} bpm"
                commentView.text = exerciseEntry?.comment.toString()
            }
        })

        deleteBtn.setOnClickListener(){
            exerciseEntryViewModel.deleteById(id)
            finish()
        }
    }
}