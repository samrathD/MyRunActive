package com.example.samrath_dhillon_myruns2.Start

import android.content.ComponentName
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MapViewModel: ViewModel(), ServiceConnection{

    private var _bundle = MutableLiveData<Bundle>()
    private var _classifyActivity = MutableLiveData<String>()
    val bundle:LiveData<Bundle>
        get() = _bundle

    val classifyActivity:LiveData<String>
        get() = _classifyActivity

    private var msgHandler : MyMsgHandler

    init {
        msgHandler = MyMsgHandler(Looper.getMainLooper())
    }

    override fun onServiceConnected(p0: ComponentName?, binder: IBinder?) {
        val tempBinder = binder as TrackingService.MyBinder

        tempBinder.setMsgHandler(msgHandler)
    }

    override fun onServiceDisconnected(componentName: ComponentName) {
        println("Service Disconnected")
    }

    inner class MyMsgHandler(looper: Looper):Handler(looper){
        override fun handleMessage(msg: Message) {
            if(msg.what == TrackingService.MSG_VAL){
                _bundle.value = msg.data
            }
            if(msg.what == TrackingService.CLASSIFICATION_VAL){
                _classifyActivity.value = msg.data.getString(TrackingService.CLASSIFICATION_KEY)
            }

        }
    }
}