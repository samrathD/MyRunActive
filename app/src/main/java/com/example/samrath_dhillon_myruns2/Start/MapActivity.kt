package com.example.samrath_dhillon_myruns2.Start

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.samrath_dhillon_myruns2.ExerciseEntryViewModel
import com.example.samrath_dhillon_myruns2.ExerciseEntryViewModelFactory
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntry
import com.example.samrath_dhillon_myruns2.Model.ExerciseEntryDatabase
import com.example.samrath_dhillon_myruns2.R
import com.example.samrath_dhillon_myruns2.Repository.ExerciseEntryRepository
import com.example.samrath_dhillon_myruns2.Util
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import java.util.Calendar
import kotlin.properties.Delegates

class MapActivity : AppCompatActivity(), OnMapReadyCallback,
GoogleMap.OnMapClickListener, GoogleMap.OnMapLongClickListener {
    private lateinit var cancelBtn: Button
    private lateinit var saveBtn: Button
    private lateinit var deleteBtn:Button
    private lateinit var activityType: String
    private lateinit var inputType:String
    private lateinit var distanceView: TextView
    private lateinit var currSpeedView: TextView
    private lateinit var climbView:TextView
    private lateinit var avgSpeedView: TextView
    private lateinit var caloriesView:TextView
    private lateinit var activityTypeView: TextView
    private lateinit var googleMapFragment: SupportMapFragment
    private lateinit var mMap: GoogleMap
    private lateinit var startMarkerOptions: MarkerOptions
    private lateinit var currentMarkerOptions: MarkerOptions
    private lateinit var startMarker:Marker
    private lateinit var currentMarker:Marker
    private lateinit var polyLineOptions: PolylineOptions
    private lateinit var polyLine:Polyline
    private lateinit var locationManager: LocationManager
    private lateinit var pathPoints: ArrayList<LatLng>
    private lateinit var pathLocations: ArrayList<Location>
    private lateinit var mapViewModel:MapViewModel
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var exerciseEntryViewModel: ExerciseEntryViewModel

    private var setStart = false
    private var distance: Float = 0F
    private var currentSpeed: Float = 0F
    private var avgSpeed: Float = 0F
    private var calories: Int = 0
    private var duration: Float = 0F
    private var climb: Float = 0F
    private var dateTime:Long = Calendar.getInstance().timeInMillis
    private lateinit var serviceIntent:Intent
    private var unBinded = true
    private var reBindNeed = false
    private var hasUnbinded = false
    private val UNBIND_KEY = "UnbindKey"
    private val HAS_UNBINDED_KEY = "HasUnbindedKey"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)
        if(savedInstanceState!=null){
            unBinded = savedInstanceState.getBoolean(UNBIND_KEY)
            hasUnbinded = savedInstanceState.getBoolean(HAS_UNBINDED_KEY)
        }
        //Views
        cancelBtn = findViewById(R.id.mapCancel)
        saveBtn = findViewById(R.id.mapSave)
        deleteBtn = findViewById(R.id.deleteButtonMap)

        googleMapFragment = supportFragmentManager.findFragmentById(R.id.googleMap) as SupportMapFragment
        distanceView = findViewById(R.id.distance)
        currSpeedView = findViewById(R.id.curSpeed)
        avgSpeedView = findViewById(R.id.avgSpeed)
        caloriesView = findViewById(R.id.calorie)
        activityTypeView = findViewById(R.id.type)
        climbView = findViewById(R.id.climb)

        googleMapFragment.getMapAsync(this)

        //Extras from Start Fragment
        val extras = intent.extras
        if(extras != null && extras.containsKey("ACTIVITY_TYPE") &&
            extras.containsKey("INPUT_TYPE") ){
            deleteBtn.visibility = View.GONE
            activityType = extras.getString("ACTIVITY_TYPE", "")
            inputType = extras.getString("INPUT_TYPE", "")
        }



        //View Model
        mapViewModel = ViewModelProvider(this).get(MapViewModel::class.java)

        //Shared Preference
        sharedPreferences = getSharedPreferences("SETTINGS_PREFERENCE",Context.MODE_PRIVATE)

        //If activity is display only
        if (extras != null) {

            if(extras.containsKey("ID")){
                cancelBtn.visibility = View.GONE
                saveBtn.visibility = View.GONE
                //add functionality for an invisible button

                //set up database
                val database = ExerciseEntryDatabase.getInstance(this)
                val exerciseEntryDatabaseDao = database.exerciseEntryDatabaseDao
                val exerciseEntryRepository = ExerciseEntryRepository(exerciseEntryDatabaseDao)
                val exerciseEntryViewModelFactory = ExerciseEntryViewModelFactory(exerciseEntryRepository)
                exerciseEntryViewModel = ViewModelProvider(this,
                    exerciseEntryViewModelFactory).get(ExerciseEntryViewModel::class.java)
            }
        }

        //On Click listeners
        cancelBtn.setOnClickListener() {
            Toast.makeText(this, "Entry Discarded", Toast.LENGTH_SHORT).show()
            //Stop Service
            val intent = Intent()
            intent.action = TrackingService.STOP_SERVICE_ACTION
            sendBroadcast(intent)
            applicationContext.unbindService(mapViewModel)
            unBinded = true
            finish()
        }

        saveBtn.setOnClickListener() {
            Toast.makeText(this, "Entry Saved", Toast.LENGTH_SHORT).show()
            var exerciseEntryBundle = Util.createExerciseEntryBundle(
                dateTime, inputType, activityType,
                distance, duration, calories, 0, "", pathPoints
            )
            val startIntent = Intent()
            startIntent.putExtras(exerciseEntryBundle)
            setResult(Activity.RESULT_OK, startIntent)

            //Stop Service
            val intent = Intent()
            intent.action = TrackingService.STOP_SERVICE_ACTION
            sendBroadcast(intent)
            applicationContext.unbindService(mapViewModel)
            unBinded = true
            finish()
        }
        pathPoints = ArrayList()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.mapType = GoogleMap.MAP_TYPE_NORMAL
        startMarkerOptions = MarkerOptions()
        currentMarkerOptions = MarkerOptions()
        polyLineOptions = PolylineOptions()

        pathLocations = ArrayList()

        val extras = intent.extras

        //If the activity is display only
        if(extras != null && extras.containsKey("ID")){
            val id = extras.getLong("ID")
            exerciseEntryViewModel.exerciseEntriesLiveData.observe(this,Observer{

                val exerciseEntry = it.find { entry-> entry.id == id }
                if(exerciseEntry!=null){
                    duration = exerciseEntry.duration
                    distance = exerciseEntry.distance
                    activityType = exerciseEntry.activityType
                    inputType = exerciseEntry.inputType
                    if(duration == 0F){
                        avgSpeed = 0F
                    }else{
                        avgSpeed = distance/Util.minToHr(duration)
                    }
                    currentSpeed = 0F
                    calories = exerciseEntry.calories
                    var jsonPathPoints = exerciseEntry.locations
                    pathPoints = Util.jsonToLatLngList(jsonPathPoints)
                }
                setMapView()
                unBinded = true
            })
            deleteBtn.setOnClickListener(){
                exerciseEntryViewModel.deleteById(id)
                finish()
            }
        } else {
            //Start service
            serviceIntent = Intent(this, TrackingService::class.java)
            applicationContext.startService(serviceIntent)
            applicationContext.bindService(serviceIntent, mapViewModel, 0)
            unBinded = false

            if(inputType == "Automatic"){
                //Start with standing
                activityType = "Standing"

                mapViewModel.classifyActivity.observe(this,Observer{classActivity->
                    activityType = classActivity
                })
            }

            //Observe live data and update mapView
            mapViewModel.bundle.observe(this, Observer { bundle ->
                currentSpeed = bundle.getFloat(TrackingService.CUR_SPEED_KEY)
                avgSpeed = bundle.getFloat(TrackingService.AVG_SPEED_KEY)
                distance = bundle.getFloat(TrackingService.DISTANCE_KEY)
                duration = bundle.getFloat(TrackingService.DURATION_KEY)
                climb = bundle.getFloat(TrackingService.CLIMB_KEY)
                calories = bundle.getInt(TrackingService.CALORIE_KEY)
                pathPoints = bundle.getParcelableArrayList(TrackingService.PATH_POINTS_KEY)!!
                dateTime = bundle.getLong(TrackingService.DATE_TIME_KEY)
                setMapView()
            })
        }
    }

    private fun setMapView(){
        if(pathPoints.isNotEmpty()){
            var currentPosition = pathPoints.last()

            //This will run if the app is pushed to background and brought forward
            //and when user is just viewing history
            if(hasUnbinded || unBinded){
                //loop through the path points array to add all the pathPoints
                polyLineOptions.points.clear()
                for(point in pathPoints){
                    polyLineOptions.add(point)
                    mMap.addPolyline(polyLineOptions)
                }
                hasUnbinded = false
            }else{
                polyLineOptions.add(pathPoints.last())
                mMap.addPolyline(polyLineOptions)
            }

            //If first time setting markers on map
            if(!setStart){
                var firstPosition = pathPoints.first()
                startMarkerOptions.position(firstPosition)
                mMap.addMarker(
                    startMarkerOptions.title("Starting Position").icon(
                        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                    )
                )!!
                currentMarkerOptions.position(currentPosition)
                currentMarker = mMap.addMarker(
                    currentMarkerOptions.title("Current Position").icon(
                        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                    )
                )!!
                setStart = true
            }
            currentMarker.position = currentPosition
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentPosition, 15f))
        }
        //Get activity Type and get units
        var unitsPreference = sharedPreferences.getString("unitPreference",getString(R.string.defaultValue))
        var units = "km"

        if(unitsPreference != getString(R.string.defaultValue)) {
            //Convert km to miles and use unit as miles
            distanceView.text = String.format("Distance: %.2f miles", Util.kiloToMile(distance))
            climbView.text = String.format("Climb: %.2f miles",Util.kiloToMile(climb))
            currSpeedView.text = String.format("Current Speed: %.2f miles/hr", currentSpeed*0.621371F)
            avgSpeedView.text = String.format("Avg speed: %.2f miles/hr",avgSpeed*0.621371F)
        }
        else{
            //Keep using the Km units and don't convert
            distanceView.text = String.format("Distance: %.2f $units", distance)
            climbView.text = String.format("Climb: %.2f miles",climb)
            currSpeedView.text = String.format("Current Speed: %.2f $units/h", currentSpeed)
            avgSpeedView.text = String.format("Avg speed: %.2f $units/h",avgSpeed)
        }
        caloriesView.text = "Calories: ${calories}"
        activityTypeView.text = "Type:${activityType}"
    }

    override fun onPause(){
        super.onPause()
        if(!unBinded){
            applicationContext.unbindService(mapViewModel)
        }
        unBinded = true
        reBindNeed = true
        hasUnbinded = true
    }

    override fun onResume() {
        super.onResume()

        if(reBindNeed){
            applicationContext.bindService(serviceIntent, mapViewModel, 0)
            reBindNeed = false

        }
    }

//    override fun onDestroy() {
//        super.onDestroy()
//        val intent = Intent()
//        intent.action = TrackingService.STOP_SERVICE_ACTION
//        sendBroadcast(intent)
//        applicationContext.unbindService(mapViewModel)
//        unBinded = true
//    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(UNBIND_KEY, unBinded)
        outState.putBoolean(HAS_UNBINDED_KEY,hasUnbinded)
    }

    override fun onMapClick(p0: LatLng) {
        //Not needed
    }

    override fun onMapLongClick(p0: LatLng) {
        //Not needed
    }
}