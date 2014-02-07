package net.derekwilson.measureme.activity.main;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import net.derekwilson.measureme.AlarmService;
import net.derekwilson.measureme.R;
import net.derekwilson.measureme.activity.editAlarm.EditAlarmActivity;
import net.derekwilson.measureme.db.repository.IRepository;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;

import roboguice.activity.RoboActivity;
import roboguice.inject.InjectView;

import com.google.inject.Inject;

import android.os.Bundle;
import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

public class MainActivity extends RoboActivity {

	@Inject
    private ILoggerFactory logger;
	
	@Inject
	private IRepository<Alarm> alarmRepo;

	@InjectView(R.id.txtStatus)
	private TextView tvStatus;

	@InjectView(R.id.bnToggleAlarms)
	private Button bnToggleAlarms;
	
	@InjectView(R.id.lvAlarms)
	private ListView lvAlarms;
	
	private boolean alarmsEnabled;
	
	private List<Alarm> alarms;

	//ArrayAdapter<Alarm> adapter;
	AlarmArrayAdapter adapter; 

	private void EditAlarm(long id)
	{
		Intent i = new Intent(this, EditAlarmActivity.class);
		i.putExtra("alarmId",id);
		startActivity(i);
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		logger.getCurrentApplicationLogger().debug("MainActivity started");
		setContentView(R.layout.activity_main);

		alarms = new ArrayList<Alarm>();
		LoadAlarms();
    	tvStatus.setText(alarms.size() + " alarms defined ");
    	
    	//adapter = new ArrayAdapter<Alarm>(this, android.R.layout.simple_list_item_1, alarms);
    	adapter = new AlarmArrayAdapter(this,alarms); 

    	lvAlarms.setAdapter(adapter);
    	lvAlarms.setOnItemClickListener(new AdapterView.OnItemClickListener() {
    		@Override
    		public void onItemClick(AdapterView<?> l, View v, int position, long id) {
    			long alarmId = alarms.get(position).getId();
    			logger.getCurrentApplicationLogger().debug("click on item {} id {}",position,alarmId);
				EditAlarm(alarmId);
			};
    	});
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}

	private void SetupAlarm()
	{
		try {
			alarmRepo.open();
		    Alarm newAlarm = new Alarm();
			Calendar calendar = Calendar.getInstance();
		    newAlarm.setStartTimeFromLong(calendar.getTimeInMillis());
		    newAlarm.setInterval(1000 * 60 * 2);
		    newAlarm.setActive(true);
		    alarmRepo.create(newAlarm);
		}
		finally {
			alarmRepo.close();
		}
	}
	
	private void LoadAlarms()
	{
		alarms.clear();
		try {
			alarmRepo.open();
			List<Alarm> loaded_alarms = alarmRepo.getAll();
			alarms.addAll(loaded_alarms);
		}
		finally {
			alarmRepo.close();
		}
		logger.getCurrentApplicationLogger().debug("{} alarms are in the DB.", alarms.size());
	}
	
	private void RefreshData()
	{
		LoadAlarms();
    	tvStatus.setText(alarms.size() + " alarms defined ");
    	
    	adapter.notifyDataSetChanged();
	}
	
	// Reaction to the menu selection
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case R.id.action_deleteAll:
				try {
					alarmRepo.open();
				    alarmRepo.deleteAll();
				}
				finally {
					alarmRepo.close();
				}
				RefreshData();
				return true;
		}
		return super.onOptionsItemSelected(item);
	}
	  
	public void onClick(View view) {
		switch(view.getId()) {
			case R.id.bnAddAlarm:
				SetupAlarm();
				RefreshData();
				break;
			case R.id.bnToggleAlarms:
				ToggleAlarmsEnabled();
				break;
		}
	}
	
	private void SetAlarms(boolean on)
	{
		logger.getCurrentApplicationLogger().debug("Alarms set to {}.", on);
    	Intent operation = new Intent(this, AlarmService.class);
    	operation.putExtra("notificationId","1");

		if (on) {
	        // Enable alarms
	    	operation.setAction(AlarmService.CREATE);
	    } else {
	        // Disable alarm
	    	operation.setAction(AlarmService.CANCEL);
	    }

        startService(operation);
	}
	
	private void ToggleAlarmsEnabled()
	{
		alarmsEnabled = !alarmsEnabled;
		
		SetAlarms(alarmsEnabled);
		
		int buttonText = (alarmsEnabled ? R.string.turn_alarms_off : R.string.turn_alarms_on);
		bnToggleAlarms.setText(buttonText);
	}
}
