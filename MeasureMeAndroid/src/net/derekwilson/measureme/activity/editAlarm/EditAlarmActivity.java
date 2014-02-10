package net.derekwilson.measureme.activity.editAlarm;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import net.derekwilson.measureme.R;
import net.derekwilson.measureme.db.repository.IRepository;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;

import android.app.DatePickerDialog.OnDateSetListener;
import android.app.TimePickerDialog.OnTimeSetListener;
import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.FragmentManager;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.inject.Inject;

import roboguice.activity.RoboActivity;
import roboguice.activity.RoboFragmentActivity;
import roboguice.inject.InjectView;

public class EditAlarmActivity extends RoboFragmentActivity implements OnDateSetListener, OnTimeSetListener {
	@Inject
    private ILoggerFactory logger;
	
	@Inject
	private IRepository<Alarm> alarmRepo;

	private Alarm alarm;

	@InjectView(R.id.txtStartDate)
	private TextView startDate;

	@InjectView(R.id.txtStartTime)
	private TextView startTime;

	@InjectView(R.id.txtRepeat)
	private TextView repeatNumber;

	@InjectView(R.id.spnRepeatStride)
	private Spinner repeatSpinner;

	@InjectView(R.id.bnSaveAlarm)
	private Button saveAlarm;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.activity_edit_alarm);

		long id = getIntent().getLongExtra("alarmId", 0);
		logger.getCurrentApplicationLogger().debug("EditAlarmActivity started - {}", id);

		LoadAlarm(id);
		CopyAlarmToLayout();
	}
	
	private void LoadAlarm(long id)
	{
		try {
			alarmRepo.open();
			alarm = alarmRepo.getById(id);
		}
		finally {
			alarmRepo.close();
		}
	}

	private void SaveAlarm(boolean isNew)
	{
		try {
			alarmRepo.open();
			if (isNew) {
				alarmRepo.create(alarm);
			}
			else {
				alarmRepo.update(alarm);
			}
		}
		finally {
			alarmRepo.close();
		}
	}

	private void CopyAlarmToLayout()
	{
		Calendar cal = alarm.getStartTime();

		DateFormat date_format = SimpleDateFormat.getDateInstance();
		startDate.setText(date_format.format(cal.getTime()));

		DateFormat time_format = SimpleDateFormat.getTimeInstance();
		startTime.setText(time_format.format(cal.getTime()));
		
		long interval = alarm.getInterval();
		int repeat = 0;
		int stride = 0;
		if (interval < (1000 * 60) * 60) {
			// less than an hour
			// the repeat is in minutes
			repeat = Math.round(interval / (1000 * 60));
			stride = 0;
		}
		else if (interval < ((1000 * 60) * 60) * 24) {
			// less than a day
			// the repeat is in hours
			repeat = Math.round(interval / ((1000 * 60) * 60));
			stride = 1;
		}
		else if (interval < (((1000 * 60) * 60) * 24) * 7) {
			// less than a week
			// the repeat is in days
			repeat = Math.round(interval / (((1000 * 60) * 60) * 24));
			stride = 2;
		}
		else {
			// the repeat is in weeks
			repeat = Math.round(interval / ((((1000 * 60) * 60) * 24) * 7));
			stride = 3;
		}

		repeatNumber.setText(String.valueOf(repeat));
		repeatSpinner.setSelection(stride);
	}

	private boolean CopyLayoutToAlarm()
	{
		int repeat = 0;

		try {
			repeat = Integer.parseInt(repeatNumber.getText().toString());
		} catch(NumberFormatException nfe) {
			 Toast.makeText(this, "Invalid repeat number", Toast.LENGTH_SHORT).show();
			 return false;
		}
		
		int stride = 0;
		switch (repeatSpinner.getSelectedItemPosition()) {
			case AdapterView.INVALID_POSITION:
				 Toast.makeText(this, "Invalid repeat number", Toast.LENGTH_SHORT).show();
				 return false;
			case 0:	// minute
				stride = (1000 * 60);
				break;
			case 1:	// hour
				stride = (1000 * 60) * 60;
				break;
			case 2:	// day
				stride = ((1000 * 60) * 60) * 24;
				break;
			case 3:	// week
				stride = (((1000 * 60) * 60) * 24) * 7;
				break;
		}
		
		alarm.setInterval(repeat * stride);
		return true;
	}
	
	public void onClick(View view) {
        FragmentManager fm = getSupportFragmentManager();
		switch(view.getId()) {
			case R.id.bnSaveAlarm:
				logger.getCurrentApplicationLogger().debug("Save Alaerm - id {}", alarm.getId());
				if (CopyLayoutToAlarm()) {
					SaveAlarm(false);
					Intent returnIntent = new Intent();
					returnIntent.putExtra("alarmId",alarm.getId());
					setResult(RESULT_OK,returnIntent);     
					finish();
				}
				break;
			case R.id.txtStartDate:
		        DatePickerFragment dateFragment = new DatePickerFragment(this,alarm.getStartTime());
		        dateFragment.show(fm, "date_picker");
		        break;
			case R.id.txtStartTime:
		        TimePickerFragment timeFragment = new TimePickerFragment(this,alarm.getStartTime());
		        timeFragment.show(fm, "time_picker");
		}
	}
	
	@Override
    public void onDateSet(DatePicker view, int year, int monthOfYear,int dayOfMonth) {
		Calendar cal = alarm.getStartTime();
		cal.set(
				year,
				monthOfYear,
				dayOfMonth,
				cal.get(Calendar.HOUR_OF_DAY),
				cal.get(Calendar.MINUTE),
				0);
		CopyAlarmToLayout();
    }

	@Override
	public void onTimeSet(TimePicker view, int hour, int minute) {
		Calendar cal = alarm.getStartTime();
		cal.set(
				cal.get(Calendar.YEAR),
				cal.get(Calendar.MONTH),
				cal.get(Calendar.DAY_OF_MONTH),
				hour,
				minute,
				0);
		CopyAlarmToLayout();
	}

}
