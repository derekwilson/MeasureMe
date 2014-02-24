package net.derekwilson.measureme;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import roboguice.RoboGuice;

import net.derekwilson.measureme.data.MeasureMeDatabaseHelper;
import net.derekwilson.measureme.ioc.IoCModule;
import net.derekwilson.measureme.logging.SlfLoggerFactory;
import android.app.Application;
import android.preference.PreferenceManager;

public class MeasureMe extends Application {
	public static final String MEASUREME_FOLDER = "MeasureMe";
	
	private static MeasureMeDatabaseHelper _dbHelper; 
	
	// Deliberately not using IoC for this - as this class is where IoC is setup
	final private Logger _logger = LoggerFactory.getLogger(MeasureMe.class);

	@Override
    public void onCreate() {
		_logger.debug("Application started");

		super.onCreate();
		PreferenceManager.setDefaultValues(this, R.xml.activity_settings, false);
		RoboGuice.setBaseApplicationInjector(this, RoboGuice.DEFAULT_STAGE, RoboGuice.newDefaultRoboModule(this), new IoCModule());

		_logger.debug("Application IoC bound");
		
		_dbHelper = new MeasureMeDatabaseHelper(this, new SlfLoggerFactory());
	}

    @Override
    public void onTerminate() {
        super.onTerminate();
        _dbHelper = null;
    }

	public static MeasureMeDatabaseHelper getDatabaseHelper() {
		return _dbHelper;
	}
}

