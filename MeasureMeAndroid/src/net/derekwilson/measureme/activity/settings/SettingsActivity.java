package net.derekwilson.measureme.activity.settings;

import roboguice.activity.RoboPreferenceActivity;

import com.google.inject.Inject;

import net.derekwilson.measureme.R;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.utility.IPreferencesHelper;
import net.derekwilson.measureme.utility.PreferencesHelper;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.RingtonePreference;

public class SettingsActivity extends RoboPreferenceActivity implements OnSharedPreferenceChangeListener {
	@Inject
    private ILoggerFactory logger;

	@Inject
    private IPreferencesHelper preferences;

	@Override
	public void onCreate(Bundle savedInstanceState) {    
	    super.onCreate(savedInstanceState);       
	    addPreferencesFromResource(R.xml.activity_settings);

        String versionName;
        final PackageManager packageManager = getApplicationContext().getPackageManager();
        if (packageManager != null) {
            try {
                PackageInfo packageInfo = packageManager.getPackageInfo(getApplicationContext().getPackageName(), 0);
                versionName = packageInfo.versionName;
            } catch (PackageManager.NameNotFoundException e) {
                versionName = null;
            }
    	    findPreference(PreferencesHelper.PREFS_VERSION).setSummary("Version " + versionName);
        }
	}

	@Override
    protected void onResume(){
        super.onResume();
        getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
    }
 
    @Override
    protected void onPause() {
        super.onPause();
        getPreferenceScreen().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this);
    }    
 
    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
		logger.getCurrentApplicationLogger().debug("onSharedPreferenceChanged key: {}", key);
        updatePreference(key);
    }   

    private void updatePreference(String key){
        Preference pref = findPreference(key);
        if (pref instanceof RingtonePreference) {
            Uri ringtoneUri = Uri.parse(preferences.GetRingtone());
    		logger.getCurrentApplicationLogger().debug("onSharedPreferenceChanged ringtoneUri: {}", ringtoneUri.toString());
            Ringtone ringtone = RingtoneManager.getRingtone(this, ringtoneUri);
            if (ringtone != null) pref.setSummary(ringtone.getTitle(this));
        }
        if (PreferencesHelper.PREFS_ALARMS_ENABLED.equals(key)) {
        	preferences.RefreshAllAlarmsInAlarmManager();
        }
    }
}
