package net.derekwilson.measureme.data.schema;

import android.database.sqlite.SQLiteDatabase;

public class MeasurementScaleTable {
	// Database table
	public static final String TABLE_MEASUREMENT_SCALE = "measurementScale";
	public static final String COLUMN_ID = "_id";
	public static final String COLUMN_MEASUREMENT_ID = "measurementId";
	public static final String COLUMN_DISPLAY = "displayText";
	public static final String COLUMN_VALUE = "value";
	public static final String COLUMN_ORDER = "displayOrder";
	public static final String COLUMN_CREATED = "created";


	// Database creation SQL statement
	private static final String DATABASE_CREATE = "create table " 
		+ TABLE_MEASUREMENT_SCALE
		+ "(" 
		+ COLUMN_ID + " integer primary key autoincrement, " 
		+ COLUMN_MEASUREMENT_ID + " integer not null CONSTRAINT fk_measurmentScale_measurment REFERENCES " + MeasurementTable.TABLE_MEASUREMENT + "(" + MeasurementTable.COLUMN_ID  + "), " 
		+ COLUMN_DISPLAY + " varchar(255) not null," 
		+ COLUMN_VALUE + " int not null," 
		+ COLUMN_ORDER + " int not null," 
		+ COLUMN_CREATED + " DATETIME DEFAULT CURRENT_TIMESTAMP"
		+ ");";

	public static void onCreate(SQLiteDatabase database) {
		database.execSQL(DATABASE_CREATE);
	}

	public static void onUpgrade(SQLiteDatabase database, int oldVersion,int newVersion) {
		database.execSQL("DROP TABLE IF EXISTS " + TABLE_MEASUREMENT_SCALE);
		onCreate(database);
	}	

	public static void onInitialiseData(SQLiteDatabase database) {
		// pain
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.PAIN_MEASURE +"')," +
						"'Worst pain ever',0,0)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE + 
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.PAIN_MEASURE +"')," +
						"'Pain that affects my life',1,1)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE + 
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.PAIN_MEASURE +"')," +
						"'Pain I can cope with',2,2)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE + 
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.PAIN_MEASURE +"')," +
						"'No pain',3,3)");
		
		// energy
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.ENERGY_MEASURE +"')," +
						"'Sleepy / Sluggish',0,0)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.ENERGY_MEASURE +"')," +
						"'Just right',1,1)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.ENERGY_MEASURE +"')," +
						"'Wired but coping',2,2)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.ENERGY_MEASURE +"')," +
						"'Overwhelmed',3,3)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.ENERGY_MEASURE +"')," +
						"'Shut down',4,4)");

		// falling asleep
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.FALLING_ASLEEP_MEASURE +"')," +
						"'Immediate',0,0)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.FALLING_ASLEEP_MEASURE +"')," +
						"'Within 20 Minutes',1,1)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.FALLING_ASLEEP_MEASURE +"')," +
						"'Up to an hour',2,2)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.FALLING_ASLEEP_MEASURE +"')," +
						"'Over an hour',3,3)");

		// sleep
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.SLEEP_MEASURE +"')," +
						"'Continuous',0,0)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.SLEEP_MEASURE +"')," +
						"'Interrupted once',1,1)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.SLEEP_MEASURE +"')," +
						"'Interrupted twice',2,2)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.SLEEP_MEASURE +"')," +
						"'Interrupted three time',3,3)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.SLEEP_MEASURE +"')," +
						"'More interrupted',4,4)");

		// wake up
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.WAKE_UP_MEASURE +"')," +
						"'Run over by a train',0,0)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.WAKE_UP_MEASURE +"')," +
						"'Groggy slow to wake up',0,0)");
		database.execSQL("INSERT INTO " + 
				TABLE_MEASUREMENT_SCALE +
					"(" + COLUMN_MEASUREMENT_ID + "," + COLUMN_DISPLAY + "," + COLUMN_VALUE + "," + COLUMN_ORDER + ")" +
					" VALUES((select " + MeasurementTable.COLUMN_ID + " from " + MeasurementTable.TABLE_MEASUREMENT + 
					" where " + MeasurementTable.COLUMN_NAME + " = '" + MeasurementTable.WAKE_UP_MEASURE +"')," +
						"'Rested & refreshed',0,0)");
	}	
}
