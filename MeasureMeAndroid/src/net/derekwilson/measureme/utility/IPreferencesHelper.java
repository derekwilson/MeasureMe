package net.derekwilson.measureme.utility;

public interface IPreferencesHelper {
	void RefreshAllAlarmsInAlarmManager();
	void SetupAlarmInAlarmManager(long alarmId, boolean enabled);
	public String GetRingtone();
	public boolean GetAlarmsEnabled();
}
