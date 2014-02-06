package net.derekwilson.measureme.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.inject.Inject;

import net.derekwilson.measureme.db.schema.AlarmTable;
import net.derekwilson.measureme.logging.ILoggerFactory;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabase.CursorFactory;
import android.database.sqlite.SQLiteOpenHelper;

public class MeasureMeDatabaseHelper extends SQLiteOpenHelper {
	@Inject
    private ILoggerFactory logger;

	private static final String DATABASE_NAME = "measureme.db";
	private static final int DATABASE_VERSION = 1;

	public MeasureMeDatabaseHelper(Context context) {
	    super(context, DATABASE_NAME, null, DATABASE_VERSION);
	  }

	@Override
	public void onCreate(SQLiteDatabase database) {
		logger.getCurrentApplicationLogger().debug("Creating database");
		AlarmTable.onCreate(database);

	}

	@Override
	public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
		logger.getCurrentApplicationLogger().debug("Upgrading database from version {} to {}", oldVersion, newVersion);
		AlarmTable.onUpgrade(database, oldVersion, newVersion);
	}
}
