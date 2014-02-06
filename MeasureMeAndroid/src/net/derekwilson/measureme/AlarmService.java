package net.derekwilson.measureme;

import java.util.Calendar;

import net.derekwilson.measureme.logging.ILoggerFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.inject.Inject;

import roboguice.service.RoboIntentService;

import android.app.AlarmManager;
import android.app.IntentService;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

public class AlarmService extends RoboIntentService {
	@Inject
    private ILoggerFactory logger;
	     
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
		logger.getCurrentApplicationLogger().debug("AlarmService onHandleIntent");
    	
    	String action = intent.getAction();
        String notificationId = intent.getStringExtra("notificationId");

		logger.getCurrentApplicationLogger().debug("AlarmService onHandleIntent {} {}", action, notificationId);

	    if (matcher.matchAction(action)) {          
	        execute(action, notificationId);
	    }
    }

	private void execute(String action, String notificationId) {
	    AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

	    // TODO: use the notificationId to get the other details from a DB
	    
	    Intent intent = new Intent(this, AlarmReceiver.class);
	    intent.putExtra("id", notificationId);
	    intent.putExtra("msg", "Hello Alarm");
	         
	    PendingIntent operation = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

	    long time = 0;
	    long triggerAtMillis = calendar.getTimeInMillis();
	    long intervalMillis = ((1000 * 60) * 1);
	    
        if (CREATE.equals(action)) {
            //am.set(AlarmManager.RTC_WAKEUP, time, operation);
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP, triggerAtMillis, intervalMillis, operation);
        } else if (CANCEL.equals(action)) {
            am.cancel(operation);
        }
	}
}
