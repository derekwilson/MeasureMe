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
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Vibrator;
import android.preference.PreferenceManager;

public class PreferencesHelper implements IPreferencesHelper {
	public static final String PREFS_ALARMS_ENABLED = "prefs_alarms_enabled";
	public static final String PREFS_ALARM_VIBRATE_ENABLED = "prefs_alarm_vibrate_enabled";
	public static final String PREFS_ALARM_SOUND_ENABLED = "prefs_alarm_sound_enabled";
	public static final String PREFS_RINGTONE = "prefs_ringtone";
	public static final String PREFS_VERSION = "prefs_version";

	@Inject
    private ILoggerFactory logger;

	@Inject
	Vibrator vibrator;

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
	
	public void SetupAlarmInAlarmManager(long alarmId) {
		boolean alarmsEnabled = GetAlarmsEnabled();
		SetupAlarmInAlarmManager(alarmId,alarmsEnabled);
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
	
	public boolean GetAlarmsEnabled() {
        return sharedPrefs.getBoolean(PREFS_ALARMS_ENABLED,true);
    }     

	public boolean GetAlarmSoundEnabled() {
        return sharedPrefs.getBoolean(PREFS_ALARM_SOUND_ENABLED,true);
    }     

	public boolean GetAlarmVibrateEnabled() {
        return sharedPrefs.getBoolean(PREFS_ALARM_VIBRATE_ENABLED,true);
    }

	public void AlarmVibrate() {
		if (GetAlarmVibrateEnabled()) {
			vibrator.vibrate(1000);
		}
	}

	public Uri GetRingtone() {
		String strRingtonePreference = sharedPrefs.getString(PREFS_RINGTONE, "DEFAULT_SOUND");        
		return Uri.parse(strRingtonePreference);
	}
	
	public Ringtone GetAlarmSound(boolean ignoreEnabled) {
		if (GetAlarmSoundEnabled() || ignoreEnabled) {
			Uri notification = GetRingtone();
			if (notification == null) {
				notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
			}
			logger.getCurrentApplicationLogger().debug("Prefs: sound: {}",notification.toString());
			Ringtone r = RingtoneManager.getRingtone(context, notification);
			if (r == null) {
				logger.getCurrentApplicationLogger().warn("Cannot play sound {}",notification.toString());
			}
			return r;
		}
		return null;
	}
}
