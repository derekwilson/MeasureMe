package net.derekwilson.measureme.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabase.CursorFactory;
import android.database.sqlite.SQLiteOpenHelper;

public class MeasureMeDatabaseHelper extends SQLiteOpenHelper {

	private static final String DATABASE_NAME = "measureme.db";
	private static final int DATABASE_VERSION = 1;

	public MeasureMeDatabaseHelper(Context context) {
	    super(context, DATABASE_NAME, null, DATABASE_VERSION);
	  }

	@Override
	public void onCreate(SQLiteDatabase database) {
		AlarmTable.onCreate(database);

	}

	@Override
	public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
		AlarmTable.onUpgrade(database, oldVersion, newVersion);
	}

}
