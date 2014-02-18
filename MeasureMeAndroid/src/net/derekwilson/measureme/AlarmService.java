package net.derekwilson.measureme;

import java.util.Calendar;

import net.derekwilson.measureme.activity.main.MainActivity;
import net.derekwilson.measureme.logging.ILoggerFactory;

import com.google.inject.Inject;

import roboguice.service.RoboIntentService;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

public class AlarmService extends RoboIntentService {
	@Inject
    private ILoggerFactory logger;

	@Inject
	private AlarmManager alarmManager;
	
	public static final String TAG = "MeasureMe.AlarmService";
	public static final String CREATE = "CREATE";
	public static final String CANCEL = "CANCEL";
	public final Calendar calendar = Calendar.getInstance();
	
    private IntentFilter matcher;
	 
    public AlarmService() {
        super(TAG);
        matcher = new IntentFilter();
        matcher.addAction(CREATE);
        matcher.addAction(CANCEL);
    }
	 
    @Override
    protected void onHandleIntent(Intent intent) {
    	String action = intent.getAction();
        long alarmId = intent.getLongExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID, 0);

		logger.getCurrentApplicationLogger().debug("AlarmService onHandleIntent {} {}", action, alarmId);

	    if (matcher.matchAction(action)) {          
	        execute(action, alarmId);
	    }
    }

	private void execute(String action, long alarmId) {
	    // TODO: special case id == -1 means do all alarms, either cancel or create
	    
	    Intent intent = new Intent(this, AlarmReceiver.class);
	    intent.putExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID, alarmId);
	         
	    PendingIntent operation = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

	    long intervalMillis = ((1000 * 60) * 1);
	    long triggerAtMillis = calendar.getTimeInMillis() + intervalMillis;
	    
        if (CREATE.equals(action)) {
            //am.set(AlarmManager.RTC_WAKEUP, time, operation);
            alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, triggerAtMillis, intervalMillis, operation);
        } else if (CANCEL.equals(action)) {
            alarmManager.cancel(operation);
        }

		logger.getCurrentApplicationLogger().debug("AlarmService complete - {}",action);
	}
}
