package net.derekwilson.measureme.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import android.database.sqlite.SQLiteDatabase;

public class AlarmTable {
	final static Logger logger = LoggerFactory.getLogger(AlarmTable.class);

	// Database table
	public static final String TABLE_ALARM = "alarm";
	public static final String COLUMN_ID = "_id";
	public static final String COLUMN_START = "start";
	public static final String COLUMN_INTERVAL = "interval";
	public static final String COLUMN_ACTIVE = "active";
	public static final String COLUMN_CREATED = "created";

	// Database creation SQL statement
	private static final String DATABASE_CREATE = "create table " 
		+ TABLE_ALARM
		+ "(" 
		+ COLUMN_ID + " integer primary key autoincrement, " 
		+ COLUMN_START + " long not null, " 
		+ COLUMN_INTERVAL + " long not null," 
		+ COLUMN_ACTIVE + " int not null," 
		+ COLUMN_CREATED + " DATETIME DEFAULT CURRENT_TIMESTAMP"
		+ ");";

	public static void onCreate(SQLiteDatabase database) {
		database.execSQL(DATABASE_CREATE);
	}

	public static void onUpgrade(SQLiteDatabase database, int oldVersion,int newVersion) {
	  
		logger.debug("Upgrading database from version {} to {}", oldVersion, newVersion);
		database.execSQL("DROP TABLE IF EXISTS " + TABLE_ALARM);
		onCreate(database);
	}	

}
