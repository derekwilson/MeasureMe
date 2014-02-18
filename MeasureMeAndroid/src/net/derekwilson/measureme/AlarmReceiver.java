package net.derekwilson.measureme;

import net.derekwilson.measureme.activity.main.MainActivity;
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

		long id = intent.getLongExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID, 0);

		logger.getCurrentApplicationLogger().debug("AlarmReceiver handleReceive {}", id);
        
	    showAlarm(context,id);
       
    }

	private void showAlarm(Context context, long id) {
		Intent showAlarmIntent = new Intent(context, ShowAlarmActivity.class);
	    showAlarmIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
	    showAlarmIntent.putExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID, id);
	    context.startActivity(showAlarmIntent);
	}
 
}