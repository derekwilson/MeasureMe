package net.derekwilson.measureme;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import roboguice.RoboGuice;

import net.derekwilson.measureme.db.MeasureMeDatabaseHelper;
import net.derekwilson.measureme.ioc.IoCModule;
import android.app.Application;
import android.database.sqlite.SQLiteDatabase;

public class MeasureMe extends Application {

	final private Logger logger = LoggerFactory.getLogger(MeasureMe.class);

	@Override
    public void onCreate() {
		logger.debug("Application started");

		super.onCreate();

		RoboGuice.setBaseApplicationInjector(this, RoboGuice.DEFAULT_STAGE, RoboGuice.newDefaultRoboModule(this), new IoCModule());

		logger.debug("Application IoC bound");
	}
}

