package net.derekwilson.measureme.activity.main;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import net.derekwilson.measureme.AlarmService;
import net.derekwilson.measureme.R;
import net.derekwilson.measureme.activity.editAlarm.EditAlarmActivity;
import net.derekwilson.measureme.activity.settings.SettingsActivity;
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
import net.derekwilson.measureme.utility.ISystemTime;

import roboguice.RoboGuice;
import roboguice.activity.RoboActivity;
import roboguice.inject.InjectResource;
import roboguice.inject.InjectView;

import com.google.inject.Inject;

import android.os.Bundle;
import android.preference.PreferenceManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.v7.app.ActionBarActivity;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ContextMenu.ContextMenuInfo;
import android.view.View.OnCreateContextMenuListener;
import android.widget.AdapterView;
import android.widget.AdapterView.AdapterContextMenuInfo;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

//public class MainActivity extends RoboActivity {
public class MainActivity extends ActionBarActivity {
	public static final String ACTIVITY_PARAM_ALARM_ID = "alarmId";
	public static final String ACTIVITY_PARAM_MEASUREMENT_ID = "measurementId";

	@Inject
    private ILoggerFactory logger;

	@Inject
    private ISystemTime systemTime;

	@Inject
    private IPreferencesHelper preferences;
	
	@Inject
	private IAlarmRepository alarmRepo;

	@Inject
	private IMeasurementRepository measurementRepo;

	AlarmArrayAdapter adapter; 
	//ArrayAdapter<Alarm> adapter;

	//@InjectView(R.id.lvAlarms)
	private ListView lvAlarms;

	private boolean alarmsEnabled;
	
	private List<Alarm> alarms;

	private void HookupControls() {
		// to get the ActionBar I have to give up the InjectView until RoboGuice 3
		// Inject is OK but its just too fiddley to get the view to work
		// we can override this for testing - cheesy but gets us out of a hole
		
		lvAlarms = (ListView)findViewById(R.id.lvAlarms);
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		// this will inject non view dependencies
		RoboGuice.getInjector(this.getApplicationContext()).injectMembers(this);		
		logger.getCurrentApplicationLogger().debug("MainActivity started");
		HookupControls();

		alarms = new ArrayList<Alarm>();
		LoadAlarms();

		// there should be no need for this
		preferences.RefreshAllAlarmsInAlarmManager();
		
    	//adapter = new ArrayAdapter<Alarm>(this, android.R.layout.simple_list_item_1, alarms);
    	adapter = new AlarmArrayAdapter(this,alarms); 

    	lvAlarms.setAdapter(adapter);
    	lvAlarms.setLongClickable(true);
    	lvAlarms.setOnItemClickListener(new AdapterView.OnItemClickListener() {
    		@Override
    		public void onItemClick(AdapterView<?> l, View v, int position, long id) {
    			// Don't let the adapter change the order of the items
    			long alarmId = alarms.get(position).getId();
    			logger.getCurrentApplicationLogger().debug("click on item {} id {}",position,alarmId);
				EditAlarm(alarmId);
			};
    	});
    	lvAlarms.setOnCreateContextMenuListener(new OnCreateContextMenuListener() {
            @Override 
            public void onCreateContextMenu(ContextMenu menu, View v, ContextMenuInfo menuInfo) { 
                MenuInflater inflater = getMenuInflater();
                inflater.inflate(R.menu.alarm_row, menu);
            }
        });
	}
	
	private void EditAlarm(long id)
	{
		Intent intent = new Intent(this, EditAlarmActivity.class);
		intent.putExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID,id);
		startActivityForResult(intent, 1);
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		if (data != null) {
	        final long alarmId = data.getLongExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID, 0);
			logger.getCurrentApplicationLogger().debug("Activity Result code {} ID {}", resultCode, alarmId);
			if (resultCode==RESULT_OK) {
				RefreshData();
			}
		}
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.action_main, menu);
		return true;
	}

	private void SetupAlarm()
	{
		alarmRepo.executeInOpenContext(new IRepositoryAction () {
			@Override public void execute() {
				List<Measurement> measurements = measurementRepo.getAll();
				logger.getCurrentApplicationLogger().debug("{} measurements are in the DB.", measurements.size());

				Alarm newAlarm = new Alarm(systemTime.getCurrentTime());
				Calendar calendar = Calendar.getInstance();
			    newAlarm.setStartTimeFromLong(calendar.getTimeInMillis());
			    newAlarm.setInterval(new Interval(1,Interval.STRIDE_DAY));
			    newAlarm.setActive(true);
			    // TODO need to clone
			    newAlarm.getMeasurements().add(measurements.get(0));
			    Alarm createdAlarm = alarmRepo.create(newAlarm);
			    if (createdAlarm != null) {
			    	preferences.SetupAlarmInAlarmManager(createdAlarm.getId(),true);
			    }
			}
		});
	}
	
	private void LoadAlarms()
	{
		alarms.clear();
		alarmRepo.executeInOpenContext(new IRepositoryAction () {
			@Override public void execute() {
				List<Alarm> loaded_alarms = alarmRepo.getAll();
				alarms.addAll(loaded_alarms);
			}
		});
		logger.getCurrentApplicationLogger().debug("{} alarms are in the DB.", alarms.size());
	}
	
	private void RefreshData()
	{
		try {
			LoadAlarms();
		}
		catch (IllegalStateException e) {
			// collision with the alarm firing
			// TODO think of something better
			LoadAlarms();
		}
    	
    	adapter.notifyDataSetChanged();
	}
	
	// Reaction to the menu selection
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case R.id.action_deleteAll:
				// disable them before we delete them
		    	preferences.SetupAlarmInAlarmManager(-1,false);
				alarmRepo.executeInOpenContext(new IRepositoryAction () {
					@Override public void execute() {
					    alarmRepo.deleteAll();
					}
				});
				RefreshData();
				return true;
			case R.id.action_addAlarm:
				SetupAlarm();
				RefreshData();
				break;
			case R.id.action_settings:
				Intent intent = new Intent(this, SettingsActivity.class);
				startActivity(intent);
		}
		return super.onOptionsItemSelected(item);
	}
	  
	public void onClick(View view) {
	}

	@Override
	public boolean onContextItemSelected(MenuItem item) {
		AdapterContextMenuInfo menuInfo = (AdapterContextMenuInfo) item.getMenuInfo(); 
	    switch (item.getItemId()) {
	    	case R.id.alarm_row_delete:
    			// Don't let the adapter change the order of the items
    			final long alarmId = alarms.get(menuInfo.position).getId();

				preferences.SetupAlarmInAlarmManager(alarmId,false);

    			logger.getCurrentApplicationLogger().debug("context delete at pos {} id {}", menuInfo.position, alarmId);
				alarmRepo.executeInOpenContext(new IRepositoryAction () {
					@Override public void execute() {
					    alarmRepo.deleteById(alarmId);
					}
				});
				RefreshData();
	    		return true;
	    	default:
	    		return super.onContextItemSelected(item);
	    }
	}

}
