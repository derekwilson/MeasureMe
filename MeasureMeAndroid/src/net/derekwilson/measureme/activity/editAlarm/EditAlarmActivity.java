package net.derekwilson.measureme.activity.editAlarm;

import java.util.Calendar;
import java.util.List;

import net.derekwilson.measureme.R;
import net.derekwilson.measureme.db.repository.IRepository;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;

import android.os.Bundle;
import android.view.View;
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
	
	@InjectView(R.id.start_date)
	private DatePicker startDate;

	@InjectView(R.id.start_time)
	private TimePicker startTime;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		long id = getIntent().getLongExtra("alarmId", 0);
		logger.getCurrentApplicationLogger().debug("EditAlarmActivity started - {}", id);

		setContentView(R.layout.alarm_edit);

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
	
	public void onClick(View view) {
		switch(view.getId()) {
			case R.id.bnSaveAlarm:
				break;
		}
	}
}
