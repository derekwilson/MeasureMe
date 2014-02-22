package net.derekwilson.measureme;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import roboguice.RoboGuice;

import net.derekwilson.measureme.ioc.IoCModule;
import android.app.Application;
import android.preference.PreferenceManager;

public class MeasureMe extends Application {
	public static final String MEASUREME_FOLDER = "MeasureMe";
	
	// Deliberately not using IoC for this - as this class is where IoC is setup
	final private Logger logger = LoggerFactory.getLogger(MeasureMe.class);

	@Override
    public void onCreate() {
		logger.debug("Application started");

		super.onCreate();
		PreferenceManager.setDefaultValues(this, R.xml.activity_settings, false);
		RoboGuice.setBaseApplicationInjector(this, RoboGuice.DEFAULT_STAGE, RoboGuice.newDefaultRoboModule(this), new IoCModule());

		logger.debug("Application IoC bound");
	}
}

