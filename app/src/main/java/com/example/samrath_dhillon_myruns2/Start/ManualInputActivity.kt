package com.example.samrath_dhillon_myruns2.Start

import android.app.Activity
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.samrath_dhillon_myruns2.ExerciseEntryViewModel
import com.example.samrath_dhillon_myruns2.R
import com.example.samrath_dhillon_myruns2.Util
import com.google.android.gms.maps.model.LatLng


class ManualInputActivity : AppCompatActivity(), ManualDialogFragment.DialogListener{
    private lateinit var arrayAdapter:ArrayAdapter<String>
    private lateinit var listView: ListView
    private lateinit var cancelBtn: Button
    private lateinit var saveBtn: Button
    private var dataList = arrayOf("Date","Time","Duration","Distance","Calories","Heart Rate","Comment")

    //Variables to hold input values
    private var selectedDate: String? = null
    private var selectedTime: String? = null
    private  var calendar = Calendar.getInstance()
    private var dateTime:Long = 0L
    private var duration: Float = 0F
    private var distance: Float = 0F
    private var calories: Int = 0
    private var heartRate: Int = 0
    private var comment: String = ""
    private lateinit var activityType:String
    private lateinit var inputType: String


    private lateinit var exerciseEntryViewModel: ExerciseEntryViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manual_input)

        //Extras
        val extras = intent.extras
        if(extras != null){
            activityType = extras.getString("ACTIVITY_TYPE", "")
            inputType = extras.getString("INPUT_TYPE", "")
        }
        //Views
        cancelBtn = findViewById(R.id.manualCancel)
        saveBtn = findViewById(R.id.manualSave)
        listView = findViewById(R.id.dataList)
        arrayAdapter = ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,dataList)
        listView.adapter = arrayAdapter

        //Button Functionality
        cancelBtn.setOnClickListener(){
            Toast.makeText(this,"Entry Discarded", Toast.LENGTH_SHORT).show()
            finish()
        }
        saveBtn.setOnClickListener(){
            Toast.makeText(this,"Entry Saved", Toast.LENGTH_SHORT).show()
            //If user did not pick date and time pick our own
            if (selectedDate == null) {
                selectedDate = "${calendar.get(Calendar.YEAR)}/${calendar.get(Calendar.MONTH)+1}/${calendar.get(Calendar.DAY_OF_MONTH)}"
            }
            if (selectedTime == null) {
                selectedTime = "${calendar.get(Calendar.HOUR_OF_DAY)}:${calendar.get(Calendar.MINUTE)}"
            }

            dateTime = calendar.timeInMillis
            var pathPoints = ArrayList<LatLng>()
            val bundle = Util.createExerciseEntryBundle(dateTime, inputType ,activityType,
                distance,duration,calories,heartRate,comment,pathPoints)
            val intent = Intent()
            intent.putExtras(bundle)
            setResult(Activity.RESULT_OK,intent)
            finish()
        }
//

        //Open dialogs when user clicks list items
        listView.setOnItemClickListener { adapterView, view, i, l ->
            val selectedItem = dataList[i]
            val bundle = Bundle()
            val manualDialog = ManualDialogFragment()
//            Pass the arguments to ManualDialogFragment based on what user clicked
            when(selectedItem){
                "Date"->{
                    bundle.putString(ManualDialogFragment.DATE,"Date")
                    manualDialog.arguments = bundle
                    manualDialog.show(supportFragmentManager,"tag")
                }
                "Time"->{
                    bundle.putString(ManualDialogFragment.TIME,"Time")
                    manualDialog.arguments = bundle
                    manualDialog.show(supportFragmentManager,"tag")
                }
                "Duration"->{
                    bundle.putString(ManualDialogFragment.TITLE,"Duration")
                    bundle.putString(ManualDialogFragment.HINT,"Enter Duration Here")
                    bundle.putInt(ManualDialogFragment.INPUT_TYPE,InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
                    manualDialog.arguments = bundle
                    manualDialog.show(supportFragmentManager,"tag")
                }
                "Distance"->{
                    bundle.putString(ManualDialogFragment.TITLE,"Distance")
                    bundle.putString(ManualDialogFragment.HINT,"Enter Distance Here")
                    bundle.putInt(ManualDialogFragment.INPUT_TYPE,InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
                    manualDialog.arguments = bundle
                    manualDialog.show(supportFragmentManager,"tag")

                }
                "Calories"->{
                    bundle.putString(ManualDialogFragment.TITLE,"Calories")
                    bundle.putString(ManualDialogFragment.HINT,"Enter Calories Here")
                    bundle.putInt(ManualDialogFragment.INPUT_TYPE,InputType.TYPE_CLASS_NUMBER)
                    manualDialog.arguments = bundle
                    manualDialog.show(supportFragmentManager,"tag")
                }
                "Heart Rate"->{
                    bundle.putString(ManualDialogFragment.TITLE,"Heart Rate")
                    bundle.putString(ManualDialogFragment.HINT,"Enter Heart Rate Here")
                    bundle.putInt(ManualDialogFragment.INPUT_TYPE,InputType.TYPE_CLASS_NUMBER)
                    manualDialog.arguments = bundle
                    manualDialog.show(supportFragmentManager,"tag")
                }
                "Comment"->{
                    bundle.putString(ManualDialogFragment.TITLE,"Comment")
                    bundle.putString(ManualDialogFragment.HINT,"How did it go? Notes here")
                    bundle.putInt(ManualDialogFragment.INPUT_TYPE,InputType.TYPE_CLASS_TEXT)
                    manualDialog.arguments = bundle
                    manualDialog.show(supportFragmentManager,"tag")
                }
            }
        }
    }

    override fun onDataEntered(key:String,value:String){
        when(key){
            "Date"-> selectedDate = value
            "Time"->selectedTime = value
            "Duration" -> {
                if(value != "") {
                    duration = value.toFloat()
                }
            }
            "Distance" -> {
                if(value!=""){
                    distance = value.toFloat()
                }
            }
            "Calories" -> {
                if(value!=""){
                    calories = value.toInt()
                }
            }
            "Heart Rate" -> {
                if(value!=""){
                    heartRate = value.toInt()
                }
            }
            "Comment" -> comment = value
        }
        //Combine date and time to make a calendar type variable
        if (selectedDate != null && selectedTime != null) {
            val (year, month, day) = selectedDate!!.split("/").map { it.toInt() }
            val (hour, minute) = selectedTime!!.split(":").map { it.toInt() }

            calendar.apply {
                set(year, month-1, day, hour, minute)
            }

        }
    }
}