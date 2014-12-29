package net.derekwilson.measureme.activity.editAlarm;

import java.util.Calendar;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.app.Dialog;
import android.os.Bundle;
import android.support.v4.app.DialogFragment;

public class DatePickerFragment extends DialogFragment {
	private OnDateSetListener listener;
	private Calendar calendar;

	public DatePickerFragment() {}

    @SuppressLint("ValidFragment")
	public DatePickerFragment(OnDateSetListener listener, Calendar calendar) {
		// TODO - use setArguments and getArguments
        this.listener=listener;
        this.calendar=calendar;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Create a new instance of TimePickerDialog and return it
        return new DatePickerDialog(getActivity(), listener, year,month,day);
    }
}
