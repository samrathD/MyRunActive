package com.example.samrath_dhillon_myruns2.History

import android.content.Context
import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.core.content.ContentProviderCompat.requireContext
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntry
import com.example.samrath_dhillon_myruns2.R
import com.example.samrath_dhillon_myruns2.Start.DisplayEntryActivity
import com.example.samrath_dhillon_myruns2.Start.MapActivity
import com.example.samrath_dhillon_myruns2.Util
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MyHistoryAdapter(private val context: Context, private var exerciseEntryList: List<ExerciseEntry>):BaseAdapter() {
    // Update the date and time format pattern for abbreviated month
    private val dateTimeFormat = SimpleDateFormat("HH:mm MMM dd yyyy", Locale.getDefault())

    override fun getItem(position: Int): Any {
        return exerciseEntryList.get(position)
    }
    override fun getItemId(position: Int): Long {
        return position.toLong()
    }
    override fun getCount(): Int {
        return exerciseEntryList.size
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view:View = View.inflate(context, R.layout.history_list_adapter,null)
        val historyTitle = view.findViewById<TextView>(R.id.historyTitle)
        val historyText = view.findViewById<TextView>(R.id.historyText)

        val inputType = exerciseEntryList.get(position).inputType
        val activityType = exerciseEntryList.get(position).activityType
        val timeStamp = exerciseEntryList.get(position).dateTime

        var distance = exerciseEntryList.get(position).distance
        val duration = exerciseEntryList.get(position).duration
        val durationMin = duration.toInt()
        val durationSeconds = ((duration - durationMin) * 60).toInt()

        // Date
        val formattedDateTime = dateTimeFormat.format(timeStamp)

        //Units
        val sharedPreferences = context.getSharedPreferences("SETTINGS_PREFERENCE",Context.MODE_PRIVATE)
        val unitsPreference = sharedPreferences.getString("unitPreference",context.getString(R.string.defaultValue))
        var units = "Kilometers"
        if(unitsPreference != context.getString(R.string.defaultValue)) {
            //Convert km to miles and use unit as miles
            distance = Util.kiloToMile(distance)
            units = "Miles"
        }
        else{
            //Keep using the Km units and don't convert
            units = "Kilometers"
        }

        historyTitle.text = "$inputType: $activityType, $formattedDateTime"
        historyText.text = "${distance} ${units}, ${durationMin}min ${durationSeconds}secs"

        //Set on click listener on each entry
        view.setOnClickListener(){
            if(inputType == "Manual Entry"){
                val intent: Intent = Intent(context,DisplayEntryActivity::class.java)
                intent.putExtra("ID",exerciseEntryList.get(position).id)
                context.startActivity(intent)
            }
            else{
                val intent: Intent = Intent(context,MapActivity::class.java)
                intent.putExtra("ID",exerciseEntryList.get(position).id)
                context.startActivity(intent)
            }
        }

        return view
    }

    fun replace(newExerciseEntryList: List<ExerciseEntry>){
        exerciseEntryList = newExerciseEntryList
        notifyDataSetChanged()
    }
}