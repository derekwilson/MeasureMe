package net.derekwilson.measureme.db;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.derekwilson.measureme.MeasureMe;
import net.derekwilson.measureme.model.Alarm;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

public class AlarmDataSource {

	final Logger logger = LoggerFactory.getLogger(AlarmDataSource.class);

	private SQLiteDatabase database;
	private MeasureMeDatabaseHelper dbHelper;
	private String[] allColumns = {
			AlarmTable.COLUMN_ID,
			AlarmTable.COLUMN_START,
			AlarmTable.COLUMN_INTERVAL,
			AlarmTable.COLUMN_ACTIVE
			};

	public AlarmDataSource(Context context) {
		dbHelper = new MeasureMeDatabaseHelper(context);
	}

	public void open() throws SQLException {
		database = dbHelper.getWritableDatabase();
	}

	public void close() {
		dbHelper.close();
	}

	public Alarm createAlarm(Alarm alarm) {
		ContentValues values = new ContentValues();
		values.put(AlarmTable.COLUMN_START, alarm.getStartTimeAsLong());
		values.put(AlarmTable.COLUMN_INTERVAL, alarm.getInterval());
		values.put(AlarmTable.COLUMN_ACTIVE, (alarm.getActive() ? 1 : 0));
		
		long insertId = database.insert(AlarmTable.TABLE_ALARM, null,values);

		logger.debug("Alarms created with id {}.", insertId);

		Alarm newAlarm = null;
		Cursor cursor = database.query(AlarmTable.TABLE_ALARM, allColumns, AlarmTable.COLUMN_ID + " = " + insertId, null, null, null, null);
		try {
			cursor.moveToFirst();
			newAlarm = cursorToAlarm(cursor);
		}
		finally {
			if (cursor != null) {
				cursor.close();
			}
		}
		return newAlarm;
	}

	public void deleteAlarm(Alarm alarm) {
		long id = alarm.getId();
		
		logger.debug("Alarms deleted with id {}.", id);

		database.delete(AlarmTable.TABLE_ALARM, AlarmTable.COLUMN_ID + " = " + id, null);
	}

	// can only use this as long as there is only a small number of rows in the table
	public List<Alarm> getAllAlarms() {
		List<Alarm> alarms = new ArrayList<Alarm>();

		Cursor cursor = database.query(AlarmTable.TABLE_ALARM, allColumns, null, null, null, null, null);

		try {
			cursor.moveToFirst();
			while (!cursor.isAfterLast()) {
				Alarm alarm = cursorToAlarm(cursor);
				alarms.add(alarm);
				cursor.moveToNext();
			}
		}
		finally {
			// make sure to close the cursor
			if (cursor != null) {
				cursor.close();
			}
		}
		
		return alarms;
	}

	private Alarm cursorToAlarm(Cursor cursor) {
		Alarm alarm = new Alarm();
		alarm.setId(cursor.getInt((cursor.getColumnIndex(AlarmTable.COLUMN_ID))));
		alarm.setStartTimeFromLong(cursor.getLong((cursor.getColumnIndex(AlarmTable.COLUMN_START))));
		alarm.setInterval(cursor.getLong((cursor.getColumnIndex(AlarmTable.COLUMN_INTERVAL))));
		alarm.setActive((cursor.getInt((cursor.getColumnIndex(AlarmTable.COLUMN_ACTIVE))) == 0 ? false : true ));
		return alarm;
	}
}

