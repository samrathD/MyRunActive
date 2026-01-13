package com.example.samrath_dhillon_myruns2.Start

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.icu.util.Calendar
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Binder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.example.samrath_dhillon_myruns2.FFT
import com.example.samrath_dhillon_myruns2.Globals
import com.example.samrath_dhillon_myruns2.MainActivity
import com.example.samrath_dhillon_myruns2.R
import com.example.samrath_dhillon_myruns2.Util
import com.example.samrath_dhillon_myruns2.WekaClassifier
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.ArrayBlockingQueue
import kotlin.math.sqrt
import kotlin.properties.Delegates

class TrackingService: Service(), LocationListener,SensorEventListener {
    private lateinit var locationManager: LocationManager
    private lateinit var myBroadcastReceiver: MyBroadcastReceiver
    private lateinit var notificationManager: NotificationManager
    private lateinit var pathPoints: ArrayList<LatLng>
    private lateinit var myBinder:MyBinder
    private lateinit var sensorManager: SensorManager
    private lateinit var mAccBuffer: ArrayBlockingQueue<Double>

    private var lastLocation: Location? = null
    private var distance:Float = 0F
    private var climb:Float = 0F
    private var currentSpeed:Float = 0F
    private var avgSpeed:Float = 0F
    private var calories:Int = 0
    private var duration:Float = 0F
    private var dateTime:Long = 0L
    private val CHANNEL_ID = "MyRunsTracker"
    private val CHANNEL_NAME = "MyRunsChannel"
    private val NOTIFY_ID = 123
    private var lastTime by Delegates.notNull<Long>()
    private var startTime by Delegates.notNull<Long>()
    private var myMsgHandler : Handler?= null
    private var calendar = Calendar.getInstance()
    private var x:Double = 0.0
    private var y:Double = 0.0
    private var z:Double = 0.0
    private var serviceJob:Job?  = null
    private var ClassActivityArray = arrayOf("Standing","Walking","Running")

    companion object{
        val STOP_SERVICE_ACTION = "stop service action"
        val TYPE_KEY = "typeKey"
        val AVG_SPEED_KEY = "AvgSpeed"
        val CUR_SPEED_KEY = "CurSpeed"
        val CALORIE_KEY = "CalorieKey"
        val DISTANCE_KEY = "DistanceKey"
        val CLIMB_KEY = "ClimbKey"
        val PATH_POINTS_KEY = "PathPointsKey"
        val DURATION_KEY = "DurationKey"
        val DATE_TIME_KEY = "DateTimeKey"
        val CLASSIFICATION_KEY = "ClassificationKey"
        val MSG_VAL = 0
        val CLASSIFICATION_VAL = 1
    }
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate() {
        super.onCreate()
        pathPoints = ArrayList()
        myBroadcastReceiver = MyBroadcastReceiver()
        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        startTime = System.currentTimeMillis()
        lastTime = startTime
        myBinder = MyBinder()

        dateTime = calendar.timeInMillis

        //Sensor setup
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
        sensorManager.registerListener(this,sensor,SensorManager.SENSOR_DELAY_NORMAL)
        mAccBuffer = ArrayBlockingQueue<Double>(Globals.ACCELEROMETER_BUFFER_CAPACITY)

        val intentFilter = IntentFilter()
        intentFilter.addAction(STOP_SERVICE_ACTION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(myBroadcastReceiver, intentFilter, RECEIVER_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(myBroadcastReceiver, intentFilter)
        }
        serviceJob = CoroutineScope(Dispatchers.IO).launch{
            classifyActivity()
        }

        locationInit()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showNotification()
        return START_NOT_STICKY
    }


    override fun onBind(p0: Intent?): IBinder? {
        return myBinder
    }

    inner class MyBinder(): Binder() {
        fun setMsgHandler(msgHandler: Handler){
            myMsgHandler = msgHandler
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        myMsgHandler = null
        return true
    }

    override fun onLocationChanged(location: Location) {
        //Get everytime user changes location update lat
        var lat = location.latitude
        var lng = location.longitude
        var latLng = LatLng(lat,lng)
        pathPoints.add(latLng)
        var currentTime = System.currentTimeMillis()
        if(lastLocation != null){
            //calculate distance in kilometers
            var currentPosition = location
            var distanceBetweenLocations = lastLocation!!.distanceTo(currentPosition)
            distanceBetweenLocations /= 1000F
            distance+= distanceBetweenLocations

            //Calculate climb in km
            climb += ((lastLocation!!.altitude - currentPosition.altitude)/1000F).toFloat()
            //calculate speed in km/h
            var elapsedTime = currentTime-lastTime
            if(elapsedTime>0) {
                currentSpeed = distanceBetweenLocations / (elapsedTime / 3_600_000.0).toFloat()
            }else{
                currentSpeed = 0F
            }
            //Duration in minutes
            duration = Util.elapsedMinutes(startTime,currentTime)
            //calculate average speed in km/h
            avgSpeed = distance/Util.elapsedHours(startTime,currentTime)
            //calculate calories
            calories = (distance * 66).toInt()
        }

        lastTime = currentTime
        lastLocation = location

        //Send Message
        if(myMsgHandler!=null){
            sendMessage()
        }
    }

    private fun sendMessage(){
        //Creating a bundle
        var bundle = Bundle()
        bundle.putString(TYPE_KEY,"GPS")
        bundle.putFloat(AVG_SPEED_KEY,avgSpeed)
        bundle.putFloat(CUR_SPEED_KEY,currentSpeed)
        bundle.putInt(CALORIE_KEY,calories)
        bundle.putFloat(DISTANCE_KEY,distance)
        bundle.putFloat(CLIMB_KEY,climb)
        bundle.putParcelableArrayList(PATH_POINTS_KEY,pathPoints)
        bundle.putFloat(DURATION_KEY,duration)
        bundle.putLong(DATE_TIME_KEY, dateTime)
        val message = myMsgHandler!!.obtainMessage()
        message.data = bundle
        message.what = MSG_VAL

        myMsgHandler?.sendMessage(message)

    }

    private fun locationInit(){
        try{
            //get current user location if access to location services
            locationManager = getSystemService(LOCATION_SERVICE) as LocationManager

            if(!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) return
            val location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)

            if (location != null){
                onLocationChanged(location)
            }

            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0f, this)

        }catch (e: SecurityException){
            Toast.makeText(this,
                "Please give permissions to access your location",
                Toast.LENGTH_SHORT).show()
        }
    }

    inner class MyBroadcastReceiver:BroadcastReceiver(){
        override fun onReceive(context: Context, intent: Intent?) {
            stopSelf()
        }

    }

    //Notification
    @RequiresApi(Build.VERSION_CODES.O)
    private fun showNotification(){
        val notificationBuilder:NotificationCompat.Builder = NotificationCompat.Builder(
            this,
            CHANNEL_ID
        )
        notificationBuilder.setContentTitle("MyRuns")
        notificationBuilder.setContentText("Recording your path now")
        notificationBuilder.setSmallIcon(R.drawable.baseline_directions_run_24)
        notificationBuilder.setOngoing(true)
        notificationBuilder.setSilent(true)

        //Upon clicking the notification open MapActivity
        val intent = Intent(this,MapActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP

        val pendingIntent = PendingIntent.getActivity(this,0,intent,PendingIntent.FLAG_IMMUTABLE)
        notificationBuilder.setContentIntent(pendingIntent)
        val notification = notificationBuilder.build()

        if(Build.VERSION.SDK_INT>=26){
            var notificationChannel = NotificationChannel(CHANNEL_ID,
                CHANNEL_NAME,NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(notificationChannel)
        }
        notificationManager.notify(NOTIFY_ID,notification)

    }
    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        notificationManager.cancel(NOTIFY_ID)
        stopSelf()
    }
    override fun onDestroy() {
        super.onDestroy()
        println("xd:On destroy is called in service")
        locationManager.removeUpdates(this)
        unregisterReceiver(myBroadcastReceiver)
        notificationManager.cancel(NOTIFY_ID)
        serviceJob?.cancel()
//        stopSelf()
    }

    override fun onSensorChanged(event: SensorEvent?) {
//        println("xd:On sensor changed called!!!!!")
        if(event!=null && event.sensor.type == Sensor.TYPE_LINEAR_ACCELERATION){
            x = (event.values[0]).toDouble()
            y = (event.values[1]).toDouble()
            z = (event.values[2]).toDouble()
            val m = sqrt(x*x + y*y + z*z)
            try {
                mAccBuffer.add(m)
            } catch (e: IllegalStateException) {
                //If the size is small (might happen in some cases)
                val newBuf = ArrayBlockingQueue<Double>(mAccBuffer.size * 2)
                mAccBuffer.drainTo(newBuf)
                mAccBuffer = newBuf
                mAccBuffer.add(m)
            }
        }
    }
    private fun classifyActivity(){
        //Values that are added in mAccBuffer if they are = 64 then give them to Weka
        var featureVector = ArrayList<Double>(Globals.ACCELEROMETER_BLOCK_CAPACITY)
        var blockSize = 0
        var accBlock = DoubleArray(Globals.ACCELEROMETER_BLOCK_CAPACITY)
        var fft = FFT(Globals.ACCELEROMETER_BLOCK_CAPACITY)
        var im = DoubleArray(Globals.ACCELEROMETER_BLOCK_CAPACITY)
        var max = Double.MIN_VALUE
        while (true) {
            try {
                accBlock[blockSize++] = mAccBuffer.take().toDouble() // Suspend until data is available
                if (blockSize == Globals.ACCELEROMETER_BLOCK_CAPACITY) {
                    blockSize = 0
                    max = .0
                    for (`val` in accBlock) {
                        if (max < `val`) {
                            max = `val`
                        }
                    }
                    fft.fft(accBlock, im)
                    for (i in accBlock.indices) {
                        val mag = sqrt(accBlock[i] * accBlock[i] + im[i] * im[i])
                        featureVector.add(mag)
                        im[i] = 0.0 // Clear imaginary part
                    }
                    featureVector.add(max)
//                    println("xd:Max is :$max")

                    // Classify using Weka
                    val classField = WekaClassifier.classify(featureVector.toArray()).toInt()
                    val classActivity:String = ClassActivityArray[classField]
                    //Send the data
                    sendClassification(classActivity)
                    featureVector.clear()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

    }
    private fun sendClassification(classActivity: String){
        var bundle = Bundle()
        bundle.putString(CLASSIFICATION_KEY,classActivity)
        val message = myMsgHandler!!.obtainMessage()
        message.data = bundle
        message.what = CLASSIFICATION_VAL
        myMsgHandler?.sendMessage(message)

    }
    override fun onAccuracyChanged(p0: Sensor?, p1: Int) {
        //No need
    }


}