package com.example.samrath_dhillon_myruns2

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import kotlin.time.Duration

//***********************************File reterived from Class Demo**************************************************
object Util {
    private const val REQUEST_CODE_PERMISSIONS = 0

//    Keys for storing values in a bundle
    const val DATE_TIME_KEY = "dateTimeKey"
    const val INPUT_TYPE = "inputTypeKey"
    const val ACTIVITY_TYPE_KEY = "activityTypeKey"
    const val DISTANCE_KEY = "distanceKey"
    const val DURATION_KEY = "durationKey"
    const val CALORIES_KEY = "coloriesKey"
    const val HEART_RATE = "heartRateKey"
    const val PATH_POINTS_KEY = "PathPoints"
    const val COMMENT_KEY = "commentKey"

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun checkPermissions(activity: Activity?) {
        if (Build.VERSION.SDK_INT < 23) return

        val permissionsNeeded = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(activity!!, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.CAMERA)
        }

        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if(ContextCompat.checkSelfPermission(activity,Manifest.permission.POST_NOTIFICATIONS)!= PackageManager.PERMISSION_GRANTED){
            permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        // Request permissions if any are needed
        if (permissionsNeeded.isNotEmpty()) {
            ActivityCompat.requestPermissions(activity, permissionsNeeded.toTypedArray(), REQUEST_CODE_PERMISSIONS)
        }
    }


    fun getBitmap(context: Context, imgUri: Uri): Bitmap? {
        var bitmap = BitmapFactory.decodeStream(context.contentResolver.openInputStream(imgUri))
        val matrix = Matrix()
//        matrix.setRotate(90f)
        var ret = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        return ret
    }

    fun createExerciseEntryBundle(dateTime:Long,inputType: String,activityType:String,
                                  distance:Float, duration:Float, calories:Int, heartRate:Int,
                                  comment:String?,pathPoints:ArrayList<LatLng>):Bundle{
        var bundle = Bundle()
        bundle.putLong(DATE_TIME_KEY,dateTime)
        bundle.putString(INPUT_TYPE,inputType)
        bundle.putString(ACTIVITY_TYPE_KEY,activityType)
        bundle.putFloat(DISTANCE_KEY,distance)
        bundle.putFloat(DURATION_KEY,duration)
        bundle.putInt(CALORIES_KEY,calories)
        bundle.putInt(HEART_RATE,heartRate)
        bundle.putString(COMMENT_KEY,comment)
        bundle.putParcelableArrayList(PATH_POINTS_KEY,pathPoints)
        return bundle
    }

    fun kiloToMile(distance:Float):Float{
        val miles = distance / 1.609344F
        return miles
    }

    fun mileToKilo(distance: Float):Float{
        val km :Float = distance * 1.609344F
        return km
    }
    //gets elapsed time in right units
    fun elapsedSeconds(t1 : Long, t2 : Long) : Float{
        return ((t2 - t1)/1000).toFloat()
    }
    fun elapsedMinutes(t1 : Long, t2 : Long) : Float{
        return elapsedSeconds(t1, t2)/60
    }
    fun elapsedHours(t1 : Long, t2 : Long) : Float{
        return elapsedSeconds(t1, t2)/3600
    }
    fun minToHr(time: Float): Float{
        return (time/60).toFloat()
    }
    // Convert ArrayList<LatLng> to JSON string
    fun latLngListToJson(latLngList: ArrayList<LatLng>): String {
        return Gson().toJson(latLngList)
    }

    // Convert JSON string back to ArrayList<LatLng>
    fun jsonToLatLngList(json: String): ArrayList<LatLng> {
        val type = object : com.google.gson.reflect.TypeToken<ArrayList<LatLng>>() {}.type
        return Gson().fromJson(json, type)
    }


}