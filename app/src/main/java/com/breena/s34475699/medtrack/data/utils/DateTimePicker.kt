package com.breena.s34475699.medtrack.data.utils

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.icu.util.Calendar
import android.widget.DatePicker
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

class DateTimePicker {

    /**
     * Date Picker for date input.
     * */
    @Composable
    fun datePicker(
        onDateSelected: (String) -> Unit
    ): DatePickerDialog {

        val mContext = LocalContext.current
        val mCalendar = Calendar.getInstance()

        // Extract the current year, month, and day from the calendar
        val mYear = mCalendar.get(Calendar.YEAR)
        val mMonth = mCalendar.get(Calendar.MONTH)
        val mDay = mCalendar.get(Calendar.DAY_OF_MONTH)

        // Create and return DatePickerDialog
        return DatePickerDialog(
            mContext,
            { _: DatePicker, mYear: Int, mMonth: Int, mDayOfMonth: Int ->

                val selectedDate = String.Companion.format(
                    Locale.getDefault(),
                    "%04d-%02d-%02d",
                    mYear, mMonth + 1, mDayOfMonth
                )
                onDateSelected(selectedDate)

            }, mYear, mMonth, mDay
        )
    }

    /**
     * Time Picker for time input.
     * */
    @Composable
    fun timePicker(
        onTimeSelected: (String) -> Unit
    ): TimePickerDialog {

        val mContext = LocalContext.current
        val mCalendar = Calendar.getInstance()

        // Extract the current hour and minute from the calendar
        val mHour = mCalendar.get(Calendar.HOUR_OF_DAY)
        val mMinute = mCalendar.get(Calendar.MINUTE)

        // Set calendar's time to the current time
        mCalendar.time = Calendar.getInstance().time

        // Create and return TimePickerDialog
        return TimePickerDialog(
            mContext,
            { _, mHour: Int, mMinute: Int ->

                val selectedTime = String.Companion.format(
                    Locale.getDefault(),
                    "%02d:%02d",
                    mHour, mMinute
                )
                onTimeSelected(selectedTime)
            },
            mHour, mMinute, false

        )

    }

}