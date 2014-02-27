package net.derekwilson.measureme.data;

import org.slf4j.Logger;

import com.google.inject.Inject;

import net.derekwilson.measureme.data.interfaces.IRepositoryAction;
import net.derekwilson.measureme.data.schema.AlarmMeasurementTable;
import net.derekwilson.measureme.data.schema.AlarmTable;
import net.derekwilson.measureme.data.schema.MeasurementScaleTable;
import net.derekwilson.measureme.data.schema.MeasurementTable;
import net.derekwilson.measureme.logging.ILoggerFactory;
import android.content.Context;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MeasureMeDatabaseHelper extends SQLiteOpenHelper {
    private ILoggerFactory _logger;

	protected SQLiteDatabase _database;

	private static final String DATABASE_NAME = "measureme.db";
	private static final int DATABASE_VERSION = 10;

	public MeasureMeDatabaseHelper(Context context, ILoggerFactory logger) {
	    super(context, DATABASE_NAME, null, DATABASE_VERSION);
		_logger = logger;
	}

	private void initialiseData(SQLiteDatabase database) {
		MeasurementTable.onInitialiseData(database);
		MeasurementScaleTable.onInitialiseData(database);
	}
	
	public static boolean isSchemaChange(int oldVersion, int newVersion) {
		// if we need to we can put some hard coded logic in here
		// but in general as long as we are in the same block of 1,000 we consider that there has not been a schema change that affects user data
		
		int oldVersionBlock = oldVersion / 1000;
		int newVersionBlock = newVersion / 1000;
		
		return oldVersionBlock != newVersionBlock;
	}
	
	@Override
	public void onCreate(SQLiteDatabase database) {
		_logger.getCurrentApplicationLogger().debug("Creating database");
		AlarmTable.onCreate(database);
		MeasurementTable.onCreate(database);
		MeasurementScaleTable.onCreate(database);
		AlarmMeasurementTable.onCreate(database);
		
		initialiseData(database);
	}
	
	@Override
	public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
		_logger.getCurrentApplicationLogger().debug("Upgrading database from version {} to {}, userSchemaChanged {}", oldVersion, newVersion, isSchemaChange(oldVersion,newVersion));
		AlarmMeasurementTable.onUpgrade(database, oldVersion, newVersion);
		MeasurementScaleTable.onUpgrade(database, oldVersion, newVersion);
		MeasurementTable.onUpgrade(database, oldVersion, newVersion);
		AlarmTable.onUpgrade(database, oldVersion, newVersion);

		initialiseData(database);
	}
	
	public SQLiteDatabase getDatabase() {
		return _database;
	}
	
	public SQLiteDatabase open() throws SQLException {
		_database = getWritableDatabase();
		//database.setForeignKeyConstraintsEnabled(true); 
		if (!_database.isReadOnly()) {
			// Enable foreign key constraints
			_database.execSQL("PRAGMA foreign_keys=ON;");
		}
		return _database;
	}

	public void close() {
		_database.close();
	}

	// lack of generic delegates means that this function must be declared here rather than in the base class
	public void executeInOpenContext(IRepositoryAction action) {
		synchronized (this) {
			try {
				_logger.getCurrentApplicationLogger().debug("DB opened");
				open();
			    action.execute();
			}
			catch (Exception e) {
				_logger.getCurrentApplicationLogger().error("DB Error ", e);
			}
			finally {
				close();
				_logger.getCurrentApplicationLogger().debug("DB closed");
			}
		}
	}

	
}
