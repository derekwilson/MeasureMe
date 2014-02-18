package net.derekwilson.measureme.activity.showAlarm;

import com.google.inject.Inject;

import roboguice.activity.RoboActivity;
import net.derekwilson.measureme.AlarmService;
import net.derekwilson.measureme.R;
import net.derekwilson.measureme.data.repository.IAlarmRepository;
import net.derekwilson.measureme.data.repository.IMeasurementRepository;
import net.derekwilson.measureme.data.repository.IRepositoryAction;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;
import net.derekwilson.measureme.model.Measurement;
import net.derekwilson.measureme.model.MeasurementScaleValue;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ShowAlarmActivity extends RoboActivity {

	@Inject
    private ILoggerFactory logger;

	@Inject
	private IAlarmRepository alarmRepo;

	@Inject
	private IMeasurementRepository measurmentRepo;

	private Alarm _alarm;
	private Measurement _measure;

	private void LoadAlarm(final long id)
	{
		alarmRepo.executeInOpenContext(new IRepositoryAction () {
			@Override public void execute() {
				_alarm = alarmRepo.getById(id,true);
			}
		});
	}

	private void LoadMeasurement(final long id)
	{
		measurmentRepo.executeInOpenContext(new IRepositoryAction () {
			@Override public void execute() {
				_measure = measurmentRepo.getById(id,true);
			}
		});
	}

	private void RenderMeasurementScale(LinearLayout layout, Measurement measure) {
		logger.getCurrentApplicationLogger().debug("RenderMeasure Name: {}, With {} scale values", measure.getName(), measure.getScale().size());

		TextView txtTitle = new TextView(this);
		txtTitle.setText("Measure " + measure.getName());
        layout.addView(txtTitle);
		
		for (MeasurementScaleValue scaleValue : measure.getScale()) {
	        Button btnScaleValue = new Button(this);
	        btnScaleValue.setText(scaleValue.getDisplayText());
	        btnScaleValue.setId((int) scaleValue.getId());	// the DB ID is unique
	        layout.addView(btnScaleValue);
		}
	}

	private void RenderAlarm(final long id) {
		LoadAlarm(id);
		if (_alarm == null) {
			logger.getCurrentApplicationLogger().debug("ShowAlarmActivity cannot find alarm with id {}", id);
			// if the alarm data is damaged in the DB lets try and delete it
			alarmRepo.executeInOpenContext(new IRepositoryAction () {
				@Override public void execute() {
				    alarmRepo.deleteById(id);
				}
			});

	        // leave this commented out so that the turn alarms on button works on the main activity

			// now we need to remove the pending intent so the broken alarms stops ringing
			/*
	    	Intent operation = new Intent(this, AlarmService.class);
	    	operation.putExtra("alarmId",id);
	    	operation.setAction(AlarmService.CANCEL);
	        startService(operation);
			finish();
			*/

			return;
		}

		if (_alarm.getMeasurements() == null || _alarm.getMeasurements().size() < 1) {
			logger.getCurrentApplicationLogger().debug("ShowAlarmActivity no measurments specified for alarm id {}", id);

	        // leave this commented out so that the turn alarms on button works on the main activity
			//finish();
			return;
		}

		// TODO: support multiple measurements
		LinearLayout layout = (LinearLayout) findViewById(R.id.layButtonParent);
		RenderMeasurementScale(layout,_alarm.getMeasurements().get(0));
	}

	private void RenderMeasurment(final long id) {
		LoadMeasurement(id);
		if (_measure == null) {
			logger.getCurrentApplicationLogger().debug("ShowAlarmActivity cannot find measurement with id {}", id);
			finish();
			return;
		}
		
		LinearLayout layout = (LinearLayout) findViewById(R.id.layButtonParent);
		RenderMeasurementScale(layout,_measure);
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity.onCreate()");
		setContentView(R.layout.activity_show_alarm);

		long measurmentId = getIntent().getLongExtra("measurementId", -1);
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity started, MeasurmentId:  {}", measurmentId);

		long alarmId = getIntent().getLongExtra("alarmId", -1);
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity started, AlarmId {}", alarmId);

		if (alarmId != -1) {
			RenderAlarm(alarmId);
		}
		else if (measurmentId != -1) {
			RenderMeasurment(measurmentId);
		}
	}

	@Override
	public void onAttachedToWindow() {
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity - setting window flags");
		int flags = WindowManager.LayoutParams.FLAG_FULLSCREEN | 
	            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | 
	            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON;
	    this.getWindow().setFlags(flags, flags);
	}
	
	public void onClick(View view) {
		switch(view.getId()) {
			case R.id.dismissAlarm:
				logger.getCurrentApplicationLogger().debug("ShowAlarmActivity - dismissing");
				finish();
				break;
		}
	}
}
