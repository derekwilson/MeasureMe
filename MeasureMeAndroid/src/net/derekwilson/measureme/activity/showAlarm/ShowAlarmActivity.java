package net.derekwilson.measureme.activity.showAlarm;

import com.google.inject.Inject;

import roboguice.activity.RoboActivity;
import net.derekwilson.measureme.R;
import net.derekwilson.measureme.logging.ILoggerFactory;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

public class ShowAlarmActivity extends RoboActivity {

	@Inject
    private ILoggerFactory logger;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity.onCreate()");
		setContentView(R.layout.activity_show_alarm);
	}

	@Override
	public void onAttachedToWindow() {
		logger.getCurrentApplicationLogger().debug("ShowAlarmActivity - setting window flags");
		int flags = WindowManager.LayoutParams.FLAG_FULLSCREEN | 
	            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | 
	            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON;
	    this.getWindow().setFlags(flags, flags);
	}
	
	public void onClick(View view) {
		switch(view.getId()) {
			case R.id.dismissAlarm:
				logger.getCurrentApplicationLogger().debug("ShowAlarmActivity - dismissing");
				finish();
				break;
		}
	}

}
