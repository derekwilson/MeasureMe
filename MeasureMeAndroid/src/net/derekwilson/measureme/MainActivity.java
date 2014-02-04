package net.derekwilson.measureme;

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
	final Logger logger = LoggerFactory.getLogger(MainActivity.class);
	
	private TextView tvTextView;
	private int alarm_interval_minutes = 5;  
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		logger.debug("MainActivity started");
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);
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
		logger.debug("Alarms set to {}.", on);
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
