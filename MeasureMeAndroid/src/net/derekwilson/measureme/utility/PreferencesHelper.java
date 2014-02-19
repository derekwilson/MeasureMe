package net.derekwilson.measureme.utility;

import java.util.List;

import net.derekwilson.measureme.AlarmService;
import net.derekwilson.measureme.R;
import net.derekwilson.measureme.activity.main.MainActivity;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;

import com.google.inject.Inject;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class PreferencesHelper implements IPreferencesHelper {
	public static final String PREFS_ALARMS_ENABLED = "prefs_alarms_enabled";
	public static final String PREFS_ALARM_VIBRATE_ENABLED = "prefs_alarm_vibrate_enabled";
	public static final String PREFS_ALARM_SOUND_ENABLED = "prefs_alarm_sound_enabled";
	public static final String PREFS_RINGTONE = "prefs_ringtone";
	public static final String PREFS_VERSION = "prefs_version";

	@Inject
    private ILoggerFactory logger;

	private final Context context;

	private SharedPreferences sharedPrefs;
	
	@Inject
	public PreferencesHelper(Context context) {
		this.context = context;
		this.sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this.context);
	}

	public void RefreshAllAlarmsInAlarmManager() {
		boolean alarmsEnabled = GetAlarmsEnabled();
		logger.getCurrentApplicationLogger().debug("Prefs: Alarms enabled {}",alarmsEnabled);

		SetupAlarmInAlarmManager((long)-1,alarmsEnabled);
	}
	
	public void SetupAlarmInAlarmManager(long alarmId, boolean enabled) {
    	Intent operation = new Intent(this.context, AlarmService.class);
    	operation.putExtra(MainActivity.ACTIVITY_PARAM_ALARM_ID,(alarmId));
		if (enabled) {
	    	operation.setAction(AlarmService.CREATE);
	    } else {
	    	operation.setAction(AlarmService.CANCEL);
	    }
        context.startService(operation);
	}
	
	public String GetRingtone() {
        return sharedPrefs.getString(PREFS_RINGTONE, "");
    }     

	public boolean GetAlarmsEnabled() {
        return sharedPrefs.getBoolean(PREFS_ALARMS_ENABLED,true);
    }     

}
