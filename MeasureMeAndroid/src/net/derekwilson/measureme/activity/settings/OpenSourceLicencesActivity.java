package net.derekwilson.measureme.activity.settings;

import com.google.inject.Inject;

import net.derekwilson.measureme.R;
import net.derekwilson.measureme.logging.ILoggerFactory;
import android.os.Bundle;
import roboguice.activity.RoboActivity;

public class OpenSourceLicencesActivity extends RoboActivity {

	@Inject
    private ILoggerFactory logger;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		logger.getCurrentApplicationLogger().debug("OSLicencesActivity.onCreate()");
		setContentView(R.layout.activity_open_source_licences);
	}
}
