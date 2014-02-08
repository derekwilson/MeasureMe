package net.derekwilson.measureme.activity.editAlarm;

import java.util.Calendar;
import java.util.List;

import net.derekwilson.measureme.R;
import net.derekwilson.measureme.db.repository.IRepository;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.TimePicker;

import com.google.inject.Inject;

import roboguice.activity.RoboActivity;
import roboguice.inject.InjectView;

public class EditAlarmActivity extends RoboActivity {
	@Inject
    private ILoggerFactory logger;
	
	@Inject
	private IRepository<Alarm> alarmRepo;

	private Alarm alarm;

	//@InjectView(R.id.dtStartTime)
	private DatePicker startDate;

	//@InjectView(R.id.tmStartTime)
	private TimePicker startTime;

	//@InjectView(R.id.bnSaveAlarm2)
	private Button saveAlarm;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.alarm_edit);

		startDate = (DatePicker) findViewById(R.id.dtStartTime2);
		startTime = (TimePicker) findViewById(R.id.tmStartTime2);
		saveAlarm = (Button) findViewById(R.id.bnSaveAlarm2);
		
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
		//startDate.setCalendarViewShown(false);
		Calendar cal = alarm.getStartTime();
		startDate.init(
				cal.get(Calendar.YEAR),
				cal.get(Calendar.MONTH),
				cal.get(Calendar.DAY_OF_MONTH),
				null
				);
		startTime.setCurrentHour(cal.get(Calendar.HOUR_OF_DAY));
		startTime.setCurrentMinute(cal.get(Calendar.MINUTE));
	}

	private void CopyLayoutToAlarm()
	{
		Calendar cal = alarm.getStartTime();
		cal.set(
				startDate.getYear(),
				startDate.getMonth(),
				startDate.getDayOfMonth(),
				startTime.getCurrentHour(),
				startTime.getCurrentMinute(),
				0);
	}
	
	public void onClick(View view) {
		switch(view.getId()) {
			case R.id.bnSaveAlarm2:
				logger.getCurrentApplicationLogger().debug("Save Alaerm - id {}", alarm.getId());
				CopyLayoutToAlarm();
				SaveAlarm(false);
				Intent returnIntent = new Intent();
				returnIntent.putExtra("alarmId",alarm.getId());
				setResult(RESULT_OK,returnIntent);     
				finish();
				break;
		}
	}
}
