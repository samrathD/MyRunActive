package com.example.samrath_dhillon_myruns2.Model

import android.icu.util.Calendar
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.android.gms.maps.model.LatLng

@Entity(tableName = "exerciseEntry")
data class ExerciseEntry(
    @PrimaryKey(autoGenerate = true)
    var id:Long = 0L,

    @ColumnInfo(name = "dateTime")
    var dateTime:Long = 0L,

    @ColumnInfo(name = "input_type")
    var inputType: String = "",

    @ColumnInfo(name = "activity_type")
    var activityType: String = "",

    @ColumnInfo(name = "Duration")
    var duration : Float = 0F,

    @ColumnInfo(name = "Distance")
    var distance : Float = 0F,

    @ColumnInfo(name = "Calories")
    var calories: Int = 0,

    @ColumnInfo(name = "Heart Rate")
    var heartRate: Int = 0,

    @ColumnInfo(name = "Comment")
    var comment: String = "",

    @ColumnInfo(name = "locations")
    var locations: String = ""
)