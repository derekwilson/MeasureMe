package net.derekwilson.measureme.activity.showAlarm;

import java.util.List;

import com.google.inject.Inject;

import roboguice.activity.RoboActivity;
import net.derekwilson.measureme.AlarmService;
import net.derekwilson.measureme.R;
import net.derekwilson.measureme.activity.main.MainActivity;
import net.derekwilson.measureme.data.interfaces.IAlarmRepository;
import net.derekwilson.measureme.data.interfaces.IMeasurementRepository;
import net.derekwilson.measureme.data.interfaces.IRecordedMeasurementWriter;
import net.derekwilson.measureme.data.interfaces.IRepositoryAction;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;
import net.derekwilson.measureme.model.Measurement;
import net.derekwilson.measureme.model.MeasurementScaleValue;
import net.derekwilson.measureme.model.RecordedMeasurement;
import net.derekwilson.measureme.utility.IPreferencesHelper;
import net.derekwilson.measureme.utility.ISystemTime;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ShowAlarmActivity extends RoboActivity implements OnClickListener {

	class MeasurementType {
		public boolean alarm;
		public long id;
	}

	@Inject
    private ILoggerFactory logger;

	@Inject
    private IPreferencesHelper preferences;

	@Inject
    private ISystemTime systemTime;

	@Inject
	private IAlarmRepository alarmRepo;

	@Inject
	private IMeasurementRepository measurmentRepo;

	@Inject
	private IRecordedMeasurementWriter recordedMeasurementWriter;
	
	private Alarm _alarm;
	private Measurement _measure;
	private Ringtone _ringtone;

	public static final String SCALE_BUTTON_TAG = "MeasureMe.ScaleButton";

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

		// remove any existing layout
		layout.removeAllViews();
		
		TextView txtTitle = new TextView(this);
		txtTitle.setText("Measure " + measure.getName());
        layout.addView(txtTitle);
		
		for (MeasurementScaleValue scaleValue : measure.getScale()) {
	        Button btnScaleValue = new Button(this);
	        btnScaleValue.setText(scaleValue.getDisplayText());
	        btnScaleValue.setId((int) scaleValue.getId());	// the DB ID is unique
	        btnScaleValue.setTag(SCALE_BUTTON_TAG);
	        btnScaleValue.setOnClickListener(this);
	        layout.addView(btnScaleValue);
		}
	}

	private void KillAlarmInManager(long id) {
		// we need to remove the pending intent so the broken alarms stops ringing
    	Intent operation = new Intent(this, AlarmService.class);
    	operation.putExtra("alarmId",id);
    	operation.setAction(AlarmService.CANCEL);
        startService(operation);
	}
	
	private void RenderAlarm(final long id) {

		if (!preferences.getAlarmsEnabled()) {
			// belt and braces 
			// for some reason the alarm has been triggered despite them being switched off
	        logger.getCurrentApplicationLogger().warn("ShowAlarmActivity alarm triggered when they are off id {}", id);
	        KillAlarmInManager(id);
	        // ignore alarm
			finish();
			return;
		}

		LoadAlarm(id);

		if (_alarm == null) {
	        logger.getCurrentApplicationLogger().debug("ShowAlarmActivity cannot find alarm with id {}", id);

	        KillAlarmInManager(id);

			// if the alarm data is damaged in the DB lets try and delete it
			alarmRepo.executeInOpenContext(new IRepositoryAction () {
				@Override public void execute() {
				    alarmRepo.deleteById(id);
				}
			});

			finish();
			return;
		}

		if (_alarm.getMeasurements() == null || _alarm.getMeasurements().size() < 1) {
			logger.getCurrentApplicationLogger().debug("ShowAlarmActivity no measurments specified for alarm id {}", id);

	        // leave this commented out so that the turn alarms on button works on the main activity
			finish();
			return;
		}

		// TODO: support multiple measurements
		LinearLayout layout = (LinearLayout) findViewById(R.id.layButtonParent);
		RenderMeasurementScale(layout,_alarm.getMeasurements().get(0));
		RenderNonvisualPrompt();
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
		//RenderNonvisualPrompt();
	}

	private void RenderNonvisualPrompt() {
		_ringtone = preferences.getAlarmSound(false);
		if (_ringtone != null) {
			_ringtone.play();
		}
		preferences.AlarmVibrate();
	}
	
	private void Render(MeasurementType measurement) {
		if (measurement.alarm) {
			RenderAlarm(measurement.id);
		}
		else  {
			RenderMeasurment(measurement.id);
		}
	}
	
	MeasurementType ProcessIntent(Intent intent) {
		long measurmentId = intent.getLongExtra(MainActivity.ACTIVITY_PARAM_MEASUREMENT_ID, 0);
		logger.getCurrentApplicationLogger().debug("ProcessIntent, MeasurmentId: {}", measurmentId);

		long alarmId = intent.getLongExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID, 0);
		logger.getCurrentApplicationLogger().debug("ProcessIntent, AlarmId {}", alarmId);

		MeasurementType returnValue = new MeasurementType();
		returnValue.alarm = true;
		returnValue.id = -1;
		
		if (alarmId != 0) {
			returnValue.alarm = true;
			returnValue.id = alarmId;
			return returnValue;
		} else if (measurmentId != 0) {
			returnValue.alarm = false;
			returnValue.id = measurmentId;
		}
		
		return returnValue;
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity.onCreate()");
		setContentView(R.layout.activity_show_alarm);
		Render(ProcessIntent(getIntent()));
	}

    @Override
    protected void onResume() {
        super.onResume();
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity.onResume()");
    }    

    @Override
    protected void onPause() {
        super.onPause();
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity.onPause()");
		if (_ringtone != null) {
			_ringtone.stop();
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

	@Override
	protected void onNewIntent (Intent intent) {
		super.onNewIntent(intent);
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity.onNewIntent()");
		MeasurementType originalParameter = ProcessIntent(getIntent());
		MeasurementType thisParameter = ProcessIntent(intent);

		RecordSkip(originalParameter);
		
		if (originalParameter.alarm == thisParameter.alarm &&
				originalParameter.id == thisParameter.id) {
			logger.getCurrentApplicationLogger().debug("new intent is the same as the old one");
			return;
		}
		
		// the new alarm is different from the old one we need to rerender
		setIntent(intent);
		Render(ProcessIntent(getIntent()));
	}
	
	public void onClick(View view) {
		if (_ringtone != null) {
			_ringtone.stop();
		}
		switch(view.getId()) {
			case R.id.dismissAlarm:
				logger.getCurrentApplicationLogger().debug("ShowAlarmActivity - dismissing");
				finish();
				break;
		}
		//Object tag = view.getTag();
		if (SCALE_BUTTON_TAG.equals(view.getTag())) {
			if (_alarm != null) {
				RecordAlarmMeasurement(view.getId());
			}
			else if (_measure != null) {
				RecordNowMeasurement(view.getId());
			}
			finish();
		}
	}

	private void RecordSkip(MeasurementType type) {
		if (!type.alarm || _alarm == null) {
			logger.getCurrentApplicationLogger().debug("RecordSkip: cannot record as there is no alarm");
			return;
		}
		List<Measurement> measurements = _alarm.getMeasurements();
		if (measurements == null || measurements.size() < 1) {
			logger.getCurrentApplicationLogger().debug("RecordSkip: cannot record as there are no measurements alarm id {}",_alarm.getId());
			return;
		}
		
		for (Measurement measure : measurements) {
			logger.getCurrentApplicationLogger().debug("RecordSkip: {}",measure.getName());
			RecordedMeasurement data = new RecordedMeasurement();
			data.setMeasurement(measure);
			data.setMeasurementScaleValueId(-1);
			data.setLabel("skipped");
			data.setRecordedTime(systemTime.getCurrentTime());
			recordedMeasurementWriter.Write(data);
		}
	}

	private void RecordNowMeasurement(int buttonId) {
		if (_measure == null) {
			logger.getCurrentApplicationLogger().debug("RecordNowMeasurement: cannot record as there is no alarm");
			return;
		}
		RecordMeasurement(_measure,buttonId);
	}

	private void RecordAlarmMeasurement(int buttonId) {
		if (_alarm == null) {
			logger.getCurrentApplicationLogger().debug("RecordAlarmMeasurement: cannot record as there is no alarm");
			return;
		}
		List<Measurement> measurements = _alarm.getMeasurements();
		if (measurements == null || measurements.size() < 1) {
			logger.getCurrentApplicationLogger().debug("RecordAlarmMeasurement: cannot record as there are no measurements alarm id {}",_alarm.getId());
			return;
		}

		for (Measurement measure : measurements) {
			RecordMeasurement(measure,buttonId);
		}
	}
	
	private void RecordMeasurement(Measurement measure, int buttonId) {
		for (MeasurementScaleValue scaleValue : measure.getScale()) {
			if ((int) scaleValue.getId() == buttonId) {
				// we have a hit
				logger.getCurrentApplicationLogger().debug("RecordMeasurement: {} {} {}",measure.getName(),scaleValue.getDisplayText(),scaleValue.getValue());
				RecordedMeasurement data = new RecordedMeasurement();
				data.setMeasurement(measure);
				data.setMeasurementScaleValueId(scaleValue.getValue());
				data.setLabel(scaleValue.getDisplayText());
				data.setRecordedTime(systemTime.getCurrentTime());
				recordedMeasurementWriter.Write(data);
			}
		}
	}

}
