package com.example.samrath_dhillon_myruns2.Settings

import android.graphics.Bitmap
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ProfileViewModel : ViewModel() {
    val profileImage = MutableLiveData<Bitmap>()
    val tempImage = MutableLiveData<Bitmap>()
}