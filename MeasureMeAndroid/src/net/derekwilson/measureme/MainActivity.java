package net.derekwilson.measureme;

import java.util.Calendar;
import java.util.List;

import net.derekwilson.measureme.db.repository.IRepository;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import roboguice.activity.RoboActivity;
import roboguice.inject.InjectView;

import com.google.inject.Inject;

import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;
import android.widget.ToggleButton;

public class MainActivity extends RoboActivity {

	@Inject
    private ILoggerFactory logger;
	
	@Inject
	private IRepository<Alarm> alarmRepo;
	
	@InjectView(R.id.txtStatus)
	private TextView tvTextView;
	
	private int alarm_interval_minutes = 5;  
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		logger.getCurrentApplicationLogger().debug("MainActivity started - IOC RoboG ++");
		setContentView(R.layout.activity_main);

		// test data access
		
		List<Alarm> alarms;
		try {
			alarmRepo.open();
		    Alarm newAlarm = new Alarm();
			Calendar calendar = Calendar.getInstance();
		    newAlarm.setStartTimeFromLong(calendar.getTimeInMillis());
		    newAlarm.setInterval(1000 * 60 * 2);
		    newAlarm.setActive(true);
		    
		    alarmRepo.create(newAlarm);
		    alarms = alarmRepo.getAll();
		}
		finally {
			alarmRepo.close();
		}

		logger.getCurrentApplicationLogger().debug("{} alarms are in the DB.", alarms.size());
		
		// end test
		
	    SetAlarms(false);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}

	public void onToggleClicked(View view) {
	    // Is the toggle on?
	    boolean on = ((ToggleButton) view).isChecked();
	    SetAlarms(on);
	}
	
	private void SetAlarms(boolean on)
	{
		logger.getCurrentApplicationLogger().debug("Alarms set to {}.", on);
    	Intent operation = new Intent(this, AlarmService.class);
    	operation.putExtra("notificationId","1");

		if (on) {
	        // Enable alarms
	    	operation.setAction(AlarmService.CREATE);
			tvTextView.setText("Alarms will fire every "+ alarm_interval_minutes + " minutes");
	    } else {
	        // Disable alarm
	    	operation.setAction(AlarmService.CANCEL);
	    	tvTextView.setText("Alarms will not fire");
	    }

        startService(operation);
	}
}
