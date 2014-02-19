package net.derekwilson.measureme.activity.editAlarm;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import net.derekwilson.measureme.R;
import net.derekwilson.measureme.activity.main.MainActivity;
import net.derekwilson.measureme.activity.showAlarm.ShowAlarmActivity;
import net.derekwilson.measureme.data.repository.IAlarmRepository;
import net.derekwilson.measureme.data.repository.IMeasurementRepository;
import net.derekwilson.measureme.data.repository.IRepository;
import net.derekwilson.measureme.data.repository.IRepositoryAction;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;
import net.derekwilson.measureme.model.Interval;
import net.derekwilson.measureme.model.Measurement;
import net.derekwilson.measureme.utility.IPreferencesHelper;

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
import android.widget.ArrayAdapter;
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
	private IAlarmRepository alarmRepo;

	@Inject
	private IMeasurementRepository measurementRepo;

	@Inject
    private IPreferencesHelper preferences;

	private Alarm alarm;
	private List<Measurement> measurements;

	//@InjectView(R.id.txtStartDate)
	private TextView startDate;

	//@InjectView(R.id.txtStartTime)
	private TextView startTime;

	//@InjectView(R.id.txtRepeat)
	private TextView repeatNumber;

	//@InjectView(R.id.spnRepeatStride)
	private Spinner repeatSpinner;

	//@InjectView(R.id.spnMeasure)
	private Spinner measureSpinner;

	ArrayAdapter<Measurement> measureArrayAdapter;
	
	private void HookupControls() {
		// to get the ActionBar I have to give up the InjectView until RoboGuice 3
		// Inject is OK but its just too fiddley to get the view to work
		// we can override this for testing - cheesy but gets us out of a hole
		
		startDate = (TextView)findViewById(R.id.txtStartDate);
		startTime = (TextView)findViewById(R.id.txtStartTime);
		repeatNumber = (TextView)findViewById(R.id.txtRepeat);
		repeatSpinner = (Spinner)findViewById(R.id.spnRepeatStride);
		measureSpinner = (Spinner)findViewById(R.id.spnMeasure);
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
		
		long id = getIntent().getLongExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID, 0);
		logger.getCurrentApplicationLogger().debug("EditAlarmActivity started id: {}", id);

		LoadMeasurements();
		measureArrayAdapter = new ArrayAdapter<Measurement>(this,android.R.layout.simple_spinner_item, measurements);
		measureArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); // The drop down view
		measureSpinner.setAdapter(measureArrayAdapter);
		
		LoadAlarm(id);
		CopyAlarmToLayout();
	}

	private void LoadMeasurements()
	{
		measurementRepo.executeInOpenContext(new IRepositoryAction () {
			@Override public void execute() {
				measurements = measurementRepo.getAll();
			}
		});
		logger.getCurrentApplicationLogger().debug("{} measurements are in the DB.", measurements.size());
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
					// really we only need to do this is something in the alarm time has changed
					preferences.SetupAlarmInAlarmManager(alarm.getId(), true);
					Intent returnIntent = new Intent();
					returnIntent.putExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID,alarm.getId());
					setResult(RESULT_OK,returnIntent);     
					finish();
				}
				break;
			case R.id.action_deleteAlarm:
				logger.getCurrentApplicationLogger().debug("Delete Alaerm id {}", alarm.getId());
				DeleteAlarm(alarm.getId());
				preferences.SetupAlarmInAlarmManager(alarm.getId(), false);
				Intent returnIntent = new Intent();
				returnIntent.putExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID,alarm.getId());
				setResult(RESULT_OK,returnIntent);     
				finish();
				break;
			case R.id.action_measureNow:
				int selectedMeasurePosition = measureSpinner.getSelectedItemPosition();
				if (selectedMeasurePosition == AdapterView.INVALID_POSITION) {
					 Toast.makeText(this, "Invalid measurement selected", Toast.LENGTH_SHORT).show();
				}
				long measurementId = measurements.get(selectedMeasurePosition).getId();
						
				logger.getCurrentApplicationLogger().debug("Measure Now - measurement id {}", measurementId);
				Intent intent = new Intent(this, ShowAlarmActivity.class);
				intent.putExtra(MainActivity.ACTIVITY_PARAM_MEASUREMENT_ID,measurementId);
				startActivity(intent);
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
					// TODO optimise - spot when the measure has not changed
					alarmRepo.updateWithMeasurement(alarm);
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
		
		repeatNumber.setText(String.valueOf(alarm.getInterval().getValue()));
		repeatSpinner.setSelection(alarm.getInterval().getStride());
		
		// TODO fix for multiple measurements
		measureSpinner.setSelection(MeasureIdToPosition(alarm.getMeasurements().get(0).getId()));
	}

	private int MeasureIdToPosition(long id) {
		int position = 0;
		for(Measurement measure : measurements) {
			if (measure.getId() == id) {
				return position;
			}
			position++;
		}
		return 0;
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
		
		alarm.getInterval().setValue(repeat);
		alarm.getInterval().setStride(repeatSpinner.getSelectedItemPosition());
		
		List<Measurement> measures = new ArrayList<Measurement>();
		measures.add(measurements.get(measureSpinner.getSelectedItemPosition()));
		alarm.setMeasurements(measures);
		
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
