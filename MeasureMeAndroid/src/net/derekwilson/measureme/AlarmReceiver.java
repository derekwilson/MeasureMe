package net.derekwilson.measureme;

import net.derekwilson.measureme.activity.showAlarm.ShowAlarmActivity;
import net.derekwilson.measureme.logging.ILoggerFactory;

import com.google.inject.Inject;

import roboguice.receiver.RoboBroadcastReceiver;

import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends RoboBroadcastReceiver {
	@Inject
    private ILoggerFactory logger;
	 
    // handleReceive is the RoboGuice equivalent of onReceive 
	@Override
    public void handleReceive(Context context, Intent intent) {
		logger.getCurrentApplicationLogger().debug("AlarmReceiver handleReceive");

		//long id = intent.getLongExtra("id", 0);
		String id = intent.getStringExtra("id");
        String msg = intent.getStringExtra("msg");

		logger.getCurrentApplicationLogger().debug("AlarmReceiver handleReceive {} {}", id, msg);
        
	    showAlarm(context);
       
    }

	private void showAlarm(Context context) {
		Intent showAlarmIntent = new Intent(context, ShowAlarmActivity.class);
	    showAlarmIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
	    context.startActivity(showAlarmIntent);
	}
 
}