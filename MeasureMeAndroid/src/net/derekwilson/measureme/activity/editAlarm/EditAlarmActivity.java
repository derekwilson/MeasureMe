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
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.TimePicker;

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

	@InjectView(R.id.bnSaveAlarm)
	private Button saveAlarm;

	@InjectView(R.id.bnSetDate)
	private Button setDate;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.alarm_edit);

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
	}

	private void CopyLayoutToAlarm()
	{
/*
		Calendar cal = alarm.getStartTime();
		cal.set(
				startDate.getYear(),
				startDate.getMonth(),
				startDate.getDayOfMonth(),
				startTime.getCurrentHour(),
				startTime.getCurrentMinute(),
				0);
*/
	}
	
	public void onClick(View view) {
        FragmentManager fm = getSupportFragmentManager();
		switch(view.getId()) {
			case R.id.bnSaveAlarm:
				logger.getCurrentApplicationLogger().debug("Save Alaerm - id {}", alarm.getId());
				CopyLayoutToAlarm();
				SaveAlarm(false);
				Intent returnIntent = new Intent();
				returnIntent.putExtra("alarmId",alarm.getId());
				setResult(RESULT_OK,returnIntent);     
				finish();
				break;
			case R.id.bnSetDate:
		        DatePickerFragment dateFragment = new DatePickerFragment(this,alarm.getStartTime());
		        dateFragment.show(fm, "date_picker");
		        break;
			case R.id.bnSetTime:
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
