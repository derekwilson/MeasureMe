package net.derekwilson.measureme;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.derekwilson.measureme.db.MeasureMeDatabaseHelper;
import android.app.Application;
import android.database.sqlite.SQLiteDatabase;

public class MeasureMe extends Application {

	final Logger logger = LoggerFactory.getLogger(MeasureMe.class);

//	public static MeasureMeDatabaseHelper dbHelper;
//	public static SQLiteDatabase db;

	@Override
    public void onCreate() {
		logger.debug("Application started");

		super.onCreate();
         
//        dbHelper = new MeasureMeDatabaseHelper(this);
//        db = dbHelper.getWritableDatabase();        
    }
}
