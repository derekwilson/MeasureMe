package net.derekwilson.measureme.data.schema;

import android.database.sqlite.SQLiteDatabase;

public class MeasurementTable {
	// Database table
	public static final String TABLE_MEASUREMENT = "measurement";
	public static final String COLUMN_ID = "_id";
	public static final String COLUMN_NAME = "name";
	public static final String COLUMN_EDITABLE = "editable";
	public static final String COLUMN_RECORD_MISSED = "recordMissed";
	public static final String COLUMN_CREATED = "created";

	public static final String PAIN_MEASURE = "Pain"; 
	public static final String ENERGY_MEASURE = "Energy Level"; 
	public static final String FALLING_ASLEEP_MEASURE = "Falling Asleep"; 
	public static final String SLEEP_MEASURE = "Sleep"; 
	public static final String WAKE_UP_MEASURE = "Waking Up"; 
	
	// Database creation SQL statement
	private static final String DATABASE_CREATE = "create table " 
		+ TABLE_MEASUREMENT
		+ "(" 
		+ COLUMN_ID + " integer primary key autoincrement, " 
		+ COLUMN_NAME + " varchar(255) not null, " 
		+ COLUMN_EDITABLE + " int not null," 
		+ COLUMN_RECORD_MISSED + " int not null," 
		+ COLUMN_CREATED + " DATETIME DEFAULT CURRENT_TIMESTAMP"
		+ ");";

	public static void onCreate(SQLiteDatabase database) {
		database.execSQL(DATABASE_CREATE);
	}

	public static void onUpgrade(SQLiteDatabase database, int oldVersion,int newVersion) {
		database.execSQL("DROP TABLE IF EXISTS " + TABLE_MEASUREMENT);
		onCreate(database);
	}
	
	public static void onInitialiseData(SQLiteDatabase database) {
		database.execSQL("INSERT INTO " + TABLE_MEASUREMENT + "(" + COLUMN_NAME + "," + COLUMN_EDITABLE + "," + COLUMN_RECORD_MISSED + ")" +
						" VALUES('" + PAIN_MEASURE + "',0,1)");
		database.execSQL("INSERT INTO " + TABLE_MEASUREMENT + "(" + COLUMN_NAME + "," + COLUMN_EDITABLE + "," + COLUMN_RECORD_MISSED + ")" +
						" VALUES('" + ENERGY_MEASURE + "',0,1)");
		database.execSQL("INSERT INTO " + TABLE_MEASUREMENT + "(" + COLUMN_NAME + "," + COLUMN_EDITABLE + "," + COLUMN_RECORD_MISSED + ")" +
						" VALUES('" + FALLING_ASLEEP_MEASURE + "',0,1)");
		database.execSQL("INSERT INTO " + TABLE_MEASUREMENT + "(" + COLUMN_NAME + "," + COLUMN_EDITABLE + "," + COLUMN_RECORD_MISSED + ")" +
						" VALUES('" + SLEEP_MEASURE + "',0,1)");
		database.execSQL("INSERT INTO " + TABLE_MEASUREMENT + "(" + COLUMN_NAME + "," + COLUMN_EDITABLE + "," + COLUMN_RECORD_MISSED + ")" +
						" VALUES('" + WAKE_UP_MEASURE + "',0,1)");
	}
}
