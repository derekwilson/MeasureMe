package net.derekwilson.measureme.db.repository;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.inject.Inject;

import net.derekwilson.measureme.MeasureMe;
import net.derekwilson.measureme.db.MeasureMeDatabaseHelper;
import net.derekwilson.measureme.db.schema.AlarmTable;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

public class AlarmRepository extends BaseRepository implements IRepository<Alarm> {

	@Inject
    private ILoggerFactory logger;

	private String[] allColumns = {
			AlarmTable.COLUMN_ID,
			AlarmTable.COLUMN_START,
			AlarmTable.COLUMN_INTERVAL,
			AlarmTable.COLUMN_ACTIVE
			};

	@Inject
	public AlarmRepository(Context context) {
		dbHelper = new MeasureMeDatabaseHelper(context);
	}

	public Alarm create(Alarm newItem) {
		ContentValues values = new ContentValues();
		values.put(AlarmTable.COLUMN_START, newItem.getStartTimeAsLong());
		values.put(AlarmTable.COLUMN_INTERVAL, newItem.getInterval());
		values.put(AlarmTable.COLUMN_ACTIVE, (newItem.getActive() ? 1 : 0));
		
		long insertId = database.insert(AlarmTable.TABLE_ALARM, null,values);

		logger.getCurrentApplicationLogger().debug("Alarms created with id {}.", insertId);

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

	public void delete(Alarm item) {
		long id = item.getId();
		
		logger.getCurrentApplicationLogger().debug("Alarms deleted with id {}.", id);

		database.delete(AlarmTable.TABLE_ALARM, AlarmTable.COLUMN_ID + " = " + id, null);
	}

	// can only use this as long as there is only a small number of rows in the table
	public List<Alarm> getAll() {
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

