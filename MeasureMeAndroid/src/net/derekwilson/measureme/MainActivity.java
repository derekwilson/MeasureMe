package net.derekwilson.measureme;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import net.derekwilson.measureme.db.repository.IRepository;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;

import roboguice.activity.RoboActivity;
import roboguice.activity.RoboListActivity;
import roboguice.inject.InjectView;

import com.google.inject.Inject;

import android.os.Bundle;
import android.content.Intent;
import android.view.Menu;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

public class MainActivity extends RoboActivity {

	@Inject
    private ILoggerFactory logger;
	
	@Inject
	private IRepository<Alarm> alarmRepo;
	
	@InjectView(R.id.txtStatus)
	private TextView tvStatus;
	
	@InjectView(R.id.lvAlarms)
	private ListView lvAlarms;
	
	private List<Alarm> alarms;

	private void SetupAlarm()
	{
		try {
			alarmRepo.open();
		    Alarm newAlarm = new Alarm();
			Calendar calendar = Calendar.getInstance();
			SimpleDateFormat format = new SimpleDateFormat("dd/MMM/yyyy 'at' HH:mm");
			logger.getCurrentApplicationLogger().debug("New Alarm - {}", format.format(calendar.getTime()));
		    newAlarm.setStartTimeFromLong(calendar.getTimeInMillis());
			logger.getCurrentApplicationLogger().debug("New Alarm set - {}", newAlarm.toString());
		    newAlarm.setInterval(1000 * 60 * 2);
		    newAlarm.setActive(true);
		    alarmRepo.create(newAlarm);
		}
		finally {
			alarmRepo.close();
		}
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		logger.getCurrentApplicationLogger().debug("MainActivity started");
		setContentView(R.layout.activity_main);

		SetupAlarm();
		
		try {
			alarmRepo.open();
		    alarms = alarmRepo.getAll();
		}
		finally {
			alarmRepo.close();
		}
		logger.getCurrentApplicationLogger().debug("{} alarms are in the DB.", alarms.size());
    	tvStatus.setText(alarms.size() + " alarms defined ");
    	
    	ArrayAdapter<Alarm> adapter = new ArrayAdapter<Alarm>(this, android.R.layout.simple_list_item_1, alarms);
    	lvAlarms.setAdapter(adapter);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}

	public void onClick(View view) {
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
}
