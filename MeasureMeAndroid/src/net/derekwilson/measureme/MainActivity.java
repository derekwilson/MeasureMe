package net.derekwilson.measureme;

import java.util.Calendar;
import java.util.List;

import javax.inject.Inject;

import net.derekwilson.measureme.db.AlarmDataSource;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;
import android.widget.ToggleButton;

public class MainActivity extends Activity {
	@Inject
	ILoggerFactory logger;
	
	private TextView tvTextView;
	private int alarm_interval_minutes = 5;  
	
	private void initIoC() {
		MeasureMe app = (MeasureMe) getApplication(); 
        app.getObjectGraph().inject(this);
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		initIoC();
        
		logger.getApplicationLogger().debug("MainActivity started - Dagger IoC 2");
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		// test data access
		
		AlarmDataSource datasource = new AlarmDataSource(this);
		List<Alarm> alarms;
		try {
		    datasource.open();
		    Alarm newAlarm = new Alarm();
			Calendar calendar = Calendar.getInstance();
		    newAlarm.setStartTimeFromLong(calendar.getTimeInMillis());
		    newAlarm.setInterval(1000 * 60 * 2);
		    newAlarm.setActive(true);
		    
		    datasource.createAlarm(newAlarm);
		    alarms = datasource.getAllAlarms();
		}
		finally {
			datasource.close();
		}

		logger.getApplicationLogger().debug("{} alarms are in the DB.", alarms.size());
		
		// end test
		
		tvTextView = (TextView)findViewById(R.id.txtStatus);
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
		logger.getApplicationLogger().debug("Alarms set to {}.", on);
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
