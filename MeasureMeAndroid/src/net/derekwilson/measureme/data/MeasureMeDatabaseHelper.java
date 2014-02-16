package net.derekwilson.measureme.data;

import com.google.inject.Inject;

import net.derekwilson.measureme.data.schema.AlarmMeasurementTable;
import net.derekwilson.measureme.data.schema.AlarmTable;
import net.derekwilson.measureme.data.schema.MeasurementScaleTable;
import net.derekwilson.measureme.data.schema.MeasurementTable;
import net.derekwilson.measureme.logging.ILoggerFactory;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MeasureMeDatabaseHelper extends SQLiteOpenHelper {
	@Inject
    private ILoggerFactory logger;

	private static final String DATABASE_NAME = "measureme.db";
	private static final int DATABASE_VERSION = 6;

	@Inject
	public MeasureMeDatabaseHelper(Context context) {
	    super(context, DATABASE_NAME, null, DATABASE_VERSION);
	  }

	private void initialiseData(SQLiteDatabase database) {
		MeasurementTable.onInitialiseData(database);
		MeasurementScaleTable.onInitialiseData(database);
	}
	
	@Override
	public void onCreate(SQLiteDatabase database) {
		logger.getCurrentApplicationLogger().debug("Creating database");
		AlarmTable.onCreate(database);
		MeasurementTable.onCreate(database);
		MeasurementScaleTable.onCreate(database);
		AlarmMeasurementTable.onCreate(database);
		
		initialiseData(database);
	}
	
	@Override
	public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
		logger.getCurrentApplicationLogger().debug("Upgrading database from version {} to {}", oldVersion, newVersion);
		AlarmMeasurementTable.onUpgrade(database, oldVersion, newVersion);
		MeasurementScaleTable.onUpgrade(database, oldVersion, newVersion);
		MeasurementTable.onUpgrade(database, oldVersion, newVersion);
		AlarmTable.onUpgrade(database, oldVersion, newVersion);

		initialiseData(database);
	}
}
