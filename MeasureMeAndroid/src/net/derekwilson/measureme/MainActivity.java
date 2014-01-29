package net.derekwilson.measureme;

import android.os.Bundle;
import android.app.Activity;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;
import android.widget.ToggleButton;

public class MainActivity extends Activity {
	private TextView tvTextView;
	private int alarm_interval_minutes = 5;  
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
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
	    if (on) {
	        // Enable alarms
			tvTextView.setText("Alarms will fire every "+ alarm_interval_minutes + " minutes");
	    } else {
	        // Disable vibrate
			tvTextView.setText("Alarms will not fire");
	    }
	}
}
