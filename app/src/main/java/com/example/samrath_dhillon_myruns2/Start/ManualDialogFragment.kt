package com.example.samrath_dhillon_myruns2.Start

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.content.Context
import android.icu.util.Calendar
import android.os.Bundle
import android.text.InputType
import android.widget.DatePicker
import android.widget.EditText
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment

class ManualDialogFragment : DialogFragment(), DatePickerDialog.OnDateSetListener,
    TimePickerDialog.OnTimeSetListener {
    companion object{
        val DATE = "DATE_KEY"
        val TIME = "TIME_KEY"
        val TITLE = "TITLE_KEY"
        val HINT = "HINT_KEY"
        val INPUT_TYPE = "INPUT_KEY"
    }

    //Interface to pass data back to ManualInputActivity
    interface DialogListener{
        fun onDataEntered(key:String,value:String)
    }
    var listener : DialogListener?=null
    override fun onAttach(context: Context) {
        super.onAttach(context)
        listener = context as? DialogListener
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
//        Getting the arguments
        val date = arguments?.getString(DATE)
        val time = arguments?.getString(TIME)
        val title = arguments?.getString(TITLE)
        val hint = arguments?.getString(HINT)
        val inputType = arguments?.getInt(INPUT_TYPE)

        var calendar = Calendar.getInstance()
//        If user clicked on Date
        if(date!=null){
            val datePickerDialog = DatePickerDialog(requireContext(),this,
                calendar.get(Calendar.YEAR),calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH))
            return datePickerDialog
        }
//        If user clicked on time
        if(time!=null){
            val timePickerDialog = TimePickerDialog(requireContext(),this,
                calendar.get(Calendar.HOUR_OF_DAY),calendar.get(Calendar.MINUTE),true)
            return timePickerDialog
        }

        val builder = AlertDialog.Builder(requireActivity())
        builder.setTitle(title)

        val input = EditText(requireContext())
        input.inputType =  inputType ?: InputType.TYPE_CLASS_TEXT
        input.hint = hint

        builder.setView(input)

        builder.setPositiveButton("OK") { dialog, item ->
            val userInput = input.text.toString()

            //Send data to ManualInputActivity
            listener?.onDataEntered(title ?:"",userInput)
            dialog.dismiss()
        }

        builder.setNegativeButton("Cancel") { dialog, item ->
            dialog.cancel()
        }

        return builder.create()
    }

    override fun onDateSet(view: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
        listener?.onDataEntered("Date","${year}/${month + 1}/${dayOfMonth}")
    }

    override fun onTimeSet(p0: TimePicker?, hour: Int, minute: Int) {
        listener?.onDataEntered("Time","${hour}:${minute}")
    }

}