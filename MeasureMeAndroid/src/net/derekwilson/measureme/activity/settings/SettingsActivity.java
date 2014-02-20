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
import android.preference.Preference.OnPreferenceChangeListener;
import android.preference.PreferenceActivity;
import android.preference.RingtonePreference;

public class SettingsActivity extends RoboPreferenceActivity implements OnSharedPreferenceChangeListener, OnPreferenceChangeListener {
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

        // A patch to overcome OnSharedPreferenceChange not being called by RingtonePreference bug 
        RingtonePreference pref = (RingtonePreference) findPreference(PreferencesHelper.PREFS_RINGTONE);
        pref.setOnPreferenceChangeListener(this);
        updateRingtoneDisplay(pref, preferences.GetAlarmSound(true));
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

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
    	// just called for preference - and called before the preference is changed
		logger.getCurrentApplicationLogger().debug("onPreferenceChange: {}", (String) newValue);
        Ringtone ringtone = RingtoneManager.getRingtone(this, Uri.parse((String) newValue));
        updateRingtoneDisplay(preference, ringtone);
		return true;
    }
    
    private void updateRingtoneDisplay(Preference preference, Ringtone ringtone) {
        if (ringtone != null)
            preference.setSummary(ringtone.getTitle(this));
        else
            preference.setSummary("Silent");
    }
    
    private void updatePreference(String key){
        if (PreferencesHelper.PREFS_ALARMS_ENABLED.equals(key)) {
        	preferences.RefreshAllAlarmsInAlarmManager();
        }
    }
}
