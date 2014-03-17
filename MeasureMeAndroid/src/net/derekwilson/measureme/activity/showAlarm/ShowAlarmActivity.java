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
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

public class ShowAlarmActivity extends RoboActivity implements OnClickListener {

	enum AlarmState {
		New,		// the alarm has not been displayed yet
		Rang,		// the alarm has run but the measurement has not been taken yet
		Dismissed	// measurement has been taken and the alarm dismissed
	}
	
	class MeasurementType {
		public AlarmState state;
		public boolean alarm;
		public long alarmid;
		public long[] measurementids;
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

	public static final String SCALE_GROUP_TAG = "MeasureMe.ScaleGroup";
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

	private void RenderSingleButton(MeasurementScaleValue scaleValue, boolean hasMultipleMeasures, LinearLayout parent) {
        Button btnScaleValue = null;
		if (hasMultipleMeasures) {
			btnScaleValue = new RadioButton(this);
		}
		else {
	        btnScaleValue = new Button(this);
		}
        btnScaleValue.setText(scaleValue.getDisplayText());
        btnScaleValue.setId((int) scaleValue.getId());	// the DB ID is unique
        btnScaleValue.setTag(SCALE_BUTTON_TAG);
        btnScaleValue.setOnClickListener(this);

        parent.addView(btnScaleValue);
	}
	
	private void RenderMeasurementScale(LinearLayout layout, Measurement measure, boolean hasMultipleMeasures) {
		logger.getCurrentApplicationLogger().debug("RenderMeasure Name: {}, With {} scale values", measure.getName(), measure.getScale().size());

		TextView txtTitle = new TextView(this);
		txtTitle.setText("Measure " + measure.getName());
        layout.addView(txtTitle);

        RadioGroup radioGroup = null;
        if (hasMultipleMeasures) {
        	radioGroup = new RadioGroup(this);
        	radioGroup.setTag(SCALE_GROUP_TAG);
	        layout.addView(radioGroup);
        }
        
        for (int scaleValueIndex=0; scaleValueIndex<measure.getScale().size();) {

        	MeasurementScaleValue scaleValue = measure.getScale().get(scaleValueIndex++);
        	RenderSingleButton(scaleValue,hasMultipleMeasures,hasMultipleMeasures ? radioGroup : layout);

/*
        	LinearLayout row = new LinearLayout(this);

        	MeasurementScaleValue scaleValue = measure.getScale().get(scaleValueIndex++);
        	RenderSingleButton(scaleValue,hasMultipleMeasures,row);

        	if (measure.getRenderType() == Measurement.RenderType.TwoColumn) {
        		if (scaleValueIndex<measure.getScale().size()) {
                	scaleValue = measure.getScale().get(scaleValueIndex++);
                	RenderSingleButton(scaleValue,hasMultipleMeasures,row);
            	}
        	}
        	
        	if (hasMultipleMeasures) {
            	radioGroup.addView(row);
            }
            else {
    	        layout.addView(row);
            }
*/
		}
	}

	private void KillAlarmInManager(long id) {
		// we need to remove the pending intent so the broken alarms stops ringing
    	Intent operation = new Intent(this, AlarmService.class);
    	operation.putExtra("alarmId",id);
    	operation.setAction(AlarmService.CANCEL);
        startService(operation);
	}
	
	private void RenderAlarm(AlarmState state,final long id) {
        logger.getCurrentApplicationLogger().debug("RenderAlarm id {}, state {}", id, state);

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

			finish();
			return;
		}

		Button dismiss = (Button) findViewById(R.id.dismissAlarm);
		if (_alarm.hasMultipleMeasurements()) {
			dismiss.setText("Done");
		}

		LinearLayout layout = (LinearLayout) findViewById(R.id.layButtonParent);
		// remove any existing layout
		layout.removeAllViews();
		
		for (Measurement measure : _alarm.getMeasurements()) {
			RenderMeasurementScale(layout,measure,_alarm.hasMultipleMeasurements());
		}
		if (state == AlarmState.New) {
			RenderNonvisualPrompt();
		}
	}

	private void RenderMeasurments(AlarmState state,long[] measurementIds) {
		Button dismiss = (Button) findViewById(R.id.dismissAlarm);
		if (measurementIds.length > 1) {
			dismiss.setText("Done");
		}

		LinearLayout layout = (LinearLayout) findViewById(R.id.layButtonParent);
		// remove any existing layout
		layout.removeAllViews();

		for (long id : measurementIds) {
			LoadMeasurement(id);
			if (_measure == null) {
				logger.getCurrentApplicationLogger().debug("ShowAlarmActivity cannot find measurement with id {}", id);
				finish();
				return;
			}
			RenderMeasurementScale(layout,_measure,measurementIds.length > 1);
			//RenderNonvisualPrompt();
		}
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
			RenderAlarm(measurement.state,measurement.alarmid);
		}
		else  {
			RenderMeasurments(measurement.state,measurement.measurementids);
		}
		SetState(AlarmState.Rang);
	}
	
	MeasurementType ProcessIntent(Intent intent) {
		String measurmentIds = intent.getStringExtra(MainActivity.ACTIVITY_PARAM_MEASUREMENT_IDS);
		logger.getCurrentApplicationLogger().debug("ProcessIntent, MeasurmentId: {}", measurmentIds);

		long alarmId = intent.getLongExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID, 0);
		logger.getCurrentApplicationLogger().debug("ProcessIntent, AlarmId {}", alarmId);

		int state = intent.getIntExtra(MainActivity.ACTIVITY_PARAM_STATE, 0);
		logger.getCurrentApplicationLogger().debug("ProcessIntent, State {}", state);

		MeasurementType returnValue = new MeasurementType();
		returnValue.alarm = true;
		returnValue.alarmid = -1;
		returnValue.state = AlarmState.New;
		
		if (alarmId != 0) {
			returnValue.alarm = true;
			returnValue.alarmid = alarmId;
		} else if (measurmentIds != null) {
			String[] ids = measurmentIds.trim().split(",");
			returnValue.alarm = false;
			returnValue.measurementids = new long[ids.length];
			int index = 0;
			for (String id : ids) {
				returnValue.measurementids[index++] = Long.parseLong(id);
			}
		}

		switch (state) {
		case 1:
			returnValue.state = AlarmState.Rang;
			break;
		case 2:
			returnValue.state = AlarmState.Dismissed;
			break;
		default:
			returnValue.state = AlarmState.New;
			break;
		}
		
		return returnValue;
	}

	private void SetState(AlarmState newState) {
		Intent currentIntent = getIntent();
		int state = 0;
		switch (newState) {
		case New:
			state = 0;
			break;
		case Rang:
			state = 1;
			break;
		case Dismissed:
			state = 2;
			break;
		}
		currentIntent.putExtra(MainActivity.ACTIVITY_PARAM_STATE, state);
		setIntent(currentIntent);
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity.onCreate()");
		MeasurementType measurementType = ProcessIntent(getIntent());
		if (measurementType.state == AlarmState.Dismissed) {
			logger.getCurrentApplicationLogger().debug("intent has already been dismissed");
			finish();
		}

		setContentView(R.layout.activity_show_alarm);
		Render(measurementType);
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
    }    

	@Override
	public void onDestroy() {
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity.onDestroy()");
		if (_ringtone != null) {
			_ringtone.stop();
		}
		super.onDestroy();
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

		if (thisParameter.state == AlarmState.Dismissed) {
			logger.getCurrentApplicationLogger().debug("new intent has already been dismissed");
			finish();
		}
		
		RecordSkip(originalParameter);
		
		if (originalParameter.alarm == thisParameter.alarm &&
				originalParameter.alarmid == thisParameter.alarmid) {
			// cannot do multiple MeasureNow requests so we do not need to check for them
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
		
		MeasurementType measureType = ProcessIntent(getIntent());
		boolean multipleMeasures = false;
		if (measureType.alarm && _alarm != null && _alarm.hasMultipleMeasurements()) {
			multipleMeasures = true;
		}
		if (!measureType.alarm && measureType.measurementids != null && measureType.measurementids.length > 1) {
			multipleMeasures = true;
		}
		
		switch(view.getId()) {
			case R.id.dismissAlarm:
				if (multipleMeasures) {
					// we need to record any checked items
					LinearLayout layout = (LinearLayout) findViewById(R.id.layButtonParent);
					int maxGroups = layout.getChildCount();
					for (int groupIndex = 0; groupIndex < maxGroups; groupIndex++) {
						View thisGroup = layout.getChildAt(groupIndex);
						if (SCALE_GROUP_TAG.equals(thisGroup.getTag())) {
							// we have found a group
							int selectedRadioId = ((RadioGroup) thisGroup).getCheckedRadioButtonId();
							if (_alarm != null) {
								RecordAlarmMeasurement(selectedRadioId);
							}
							else {
								RecordNowMeasurement(selectedRadioId, measureType.measurementids);
							}
						}
					}
				}
				logger.getCurrentApplicationLogger().debug("ShowAlarmActivity - dismissing");
				SetState(AlarmState.Dismissed);
				finish();
				break;
		}
		if (SCALE_BUTTON_TAG.equals(view.getTag())) {
			// we only process and exit for single measurements
			if (!multipleMeasures) {
				if (_alarm != null) {
					RecordAlarmMeasurement(view.getId());
				}
				else {
					RecordNowMeasurement(view.getId(), measureType.measurementids);
				}
				SetState(AlarmState.Dismissed);
				finish();
			}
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

	private void RecordNowMeasurement(int buttonId, long[] measurementIds) {
		for (long id : measurementIds) {
			LoadMeasurement(id);
			if (_measure == null) {
				logger.getCurrentApplicationLogger().debug("RecordNowMeasurement: cannot find measurement with id {}", id);
			}
			else {
				// try all the measures that we rendered
				RecordMeasurement(_measure,buttonId);
			}
		}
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
