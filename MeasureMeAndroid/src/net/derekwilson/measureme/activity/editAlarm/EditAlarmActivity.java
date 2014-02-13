package net.derekwilson.measureme.activity.editAlarm;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import net.derekwilson.measureme.R;
import net.derekwilson.measureme.data.repository.IRepository;
import net.derekwilson.measureme.data.repository.IRepositoryAction;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;
import net.derekwilson.measureme.model.Interval;
import net.derekwilson.measureme.utility.IIntervalConverter;

import android.app.DatePickerDialog.OnDateSetListener;
import android.app.TimePickerDialog.OnTimeSetListener;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.FragmentManager;
import android.support.v7.app.ActionBar;
import android.support.v7.app.ActionBarActivity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.inject.Inject;

import roboguice.RoboGuice;
import roboguice.activity.RoboActivity;
import roboguice.activity.RoboFragmentActivity;
import roboguice.inject.InjectView;

//public class EditAlarmActivity extends RoboActionBarActivity implements OnDateSetListener, OnTimeSetListener {
public class EditAlarmActivity extends ActionBarActivity implements OnDateSetListener, OnTimeSetListener {
	@Inject
    private ILoggerFactory logger;
	
	@Inject
	private IRepository<Alarm> alarmRepo;

	@Inject
	private IIntervalConverter intervalConverter;

	private Alarm alarm;

	//@InjectView(R.id.txtStartDate)
	private TextView startDate;

	//@InjectView(R.id.txtStartTime)
	private TextView startTime;

	//@InjectView(R.id.txtRepeat)
	private TextView repeatNumber;

	//@InjectView(R.id.spnRepeatStride)
	private Spinner repeatSpinner;

	private void HookupControls() {
		// to get the ActionBar I have to give up the InjectView until RoboGuice 3
		// Inject is OK but its just too fiddley to get the view to work
		// we can override this for testing - cheesy but gets us out of a hole
		
		startDate = (TextView)findViewById(R.id.txtStartDate);
		startTime = (TextView)findViewById(R.id.txtStartTime);
		repeatNumber = (TextView)findViewById(R.id.txtRepeat);
		repeatSpinner = (Spinner)findViewById(R.id.spnRepeatStride);
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.activity_edit_alarm);

		// this will inject non view dependencies
		RoboGuice.getInjector(this.getApplicationContext()).injectMembers(this);		
		HookupControls();

		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);
		
		long id = getIntent().getLongExtra("alarmId", 0);
		logger.getCurrentApplicationLogger().debug("EditAlarmActivity started - {}", id);

		LoadAlarm(id);
		CopyAlarmToLayout();
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.action_edit_alarm, menu);
		return true;
	}

	// Reaction to the menu selection
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case R.id.action_saveAlarm:
				logger.getCurrentApplicationLogger().debug("Save Alaerm - id {}", alarm.getId());
				if (CopyLayoutToAlarm()) {
					SaveAlarm(false);
					Intent returnIntent = new Intent();
					returnIntent.putExtra("alarmId",alarm.getId());
					setResult(RESULT_OK,returnIntent);     
					finish();
				}
				break;
			case R.id.action_deleteAlarm:
				logger.getCurrentApplicationLogger().debug("Delete Alaerm - id {}", alarm.getId());
				DeleteAlarm(alarm.getId());
				Intent returnIntent = new Intent();
				returnIntent.putExtra("alarmId",alarm.getId());
				setResult(RESULT_OK,returnIntent);     
				finish();
				break;
		}
		return super.onOptionsItemSelected(item);
	}
	  
	private void DeleteAlarm(final long id)
	{
		alarmRepo.executeInOpenContext(new IRepositoryAction () {
			@Override public void execute() {
				alarmRepo.deleteById(id);
			}
		});
	}
	
	private void LoadAlarm(final long id)
	{
		alarmRepo.executeInOpenContext(new IRepositoryAction () {
			@Override public void execute() {
				alarm = alarmRepo.getById(id);
			}
		});
	}

	private void SaveAlarm(final boolean isNew)
	{
		alarmRepo.executeInOpenContext(new IRepositoryAction () {
			@Override public void execute() {
				if (isNew) {
					alarmRepo.create(alarm);
				}
				else {
					alarmRepo.update(alarm);
				}
			}
		});
	}

	private void CopyAlarmToLayout()
	{
		Calendar cal = alarm.getStartTime();

		DateFormat date_format = SimpleDateFormat.getDateInstance();
		startDate.setText(date_format.format(cal.getTime()));

		DateFormat time_format = SimpleDateFormat.getTimeInstance();
		startTime.setText(time_format.format(cal.getTime()));
		
		Interval interval = intervalConverter.ConvertFromMiliseconds(alarm.getInterval());
		repeatNumber.setText(String.valueOf(interval.getValue()));
		repeatSpinner.setSelection(interval.getStride());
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
		
		Interval interval = new Interval();
		interval.setValue(repeat);
		interval.setStride(repeatSpinner.getSelectedItemPosition());
		long intervalInMs = intervalConverter.ConvertToMilliseconds(interval);
		if (intervalInMs < 0) {
			 Toast.makeText(this, "Cannot convert interval", Toast.LENGTH_SHORT).show();
			 return false;
		}
		
		alarm.setInterval(intervalInMs);
		return true;
	}
	
	public void onClick(View view) {
        FragmentManager fm = getSupportFragmentManager();
		switch(view.getId()) {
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
