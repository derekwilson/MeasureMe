package net.derekwilson.measureme.activity.showAlarm;

import java.util.List;

import com.google.inject.Inject;

import roboguice.activity.RoboActivity;
import net.derekwilson.measureme.AlarmService;
import net.derekwilson.measureme.R;
import net.derekwilson.measureme.activity.main.MainActivity;
import net.derekwilson.measureme.data.repository.IAlarmRepository;
import net.derekwilson.measureme.data.repository.IMeasurementRepository;
import net.derekwilson.measureme.data.repository.IRepositoryAction;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;
import net.derekwilson.measureme.model.Measurement;
import net.derekwilson.measureme.model.MeasurementScaleValue;
import net.derekwilson.measureme.utility.IPreferencesHelper;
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
	private IAlarmRepository alarmRepo;

	@Inject
	private IMeasurementRepository measurmentRepo;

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

	private void RenderAlarm(final long id) {
		LoadAlarm(id);
		if (_alarm == null) {
	        logger.getCurrentApplicationLogger().debug("ShowAlarmActivity cannot find alarm with id {}", id);

			// we need to remove the pending intent so the broken alarms stops ringing
	    	Intent operation = new Intent(this, AlarmService.class);
	    	operation.putExtra("alarmId",id);
	    	operation.setAction(AlarmService.CANCEL);
	        startService(operation);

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
		RenderNonvisualPrompt();
	}

	private void RenderNonvisualPrompt() {
		_ringtone = preferences.GetAlarmSound(false);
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
	}

    @Override
    protected void onResume() {
        super.onResume();
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity.onResume()");

		Render(ProcessIntent(getIntent()));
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
		
		// TODO: record a skip over the original intent

		if (originalParameter.alarm == thisParameter.alarm &&
				originalParameter.id == thisParameter.id) {
			logger.getCurrentApplicationLogger().debug("new intent is the same as the old one");
			return;
		}
		
		// the new alarm is different from the old one we need to rerender
		setIntent(intent);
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
			RecordMeasurement(view.getId());
			finish();
		}
	}
	
	private void RecordMeasurement(int buttonId) {
		if (_alarm == null) {
			logger.getCurrentApplicationLogger().debug("RecordMeasurement: cannot record as there is no alarm");
			return;
		}
		List<Measurement> measurements = _alarm.getMeasurements();
		if (measurements == null || measurements.size() < 1) {
			logger.getCurrentApplicationLogger().debug("RecordMeasurement: cannot record as there are no measurements alarm id {}",_alarm.getId());
		}

		for (Measurement measure : measurements){
			for (MeasurementScaleValue scaleValue : measure.getScale()) {
				if ((int) scaleValue.getId() == buttonId) {
					// we have a hit
					logger.getCurrentApplicationLogger().debug("RecordMeasurement: {} {} {}",
							measure.getName(),
							scaleValue.getDisplayText(),
							scaleValue.getValue());
				}
			}
		}
	}
}
