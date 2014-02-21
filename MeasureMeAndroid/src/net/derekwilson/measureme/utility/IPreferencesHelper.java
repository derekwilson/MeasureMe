package net.derekwilson.measureme.utility;

import android.media.Ringtone;
import android.net.Uri;

public interface IPreferencesHelper {
	void RefreshAllAlarmsInAlarmManager();
	void SetupAlarmInAlarmManager(long alarmId);
	void SetupAlarmInAlarmManager(long alarmId, boolean enabled);
	Uri GetRingtone();
	boolean GetAlarmsEnabled();
	boolean GetAlarmSoundEnabled();
	boolean GetAlarmVibrateEnabled();
	void AlarmVibrate();
	Ringtone GetAlarmSound(boolean ignoreEnabled);
}
