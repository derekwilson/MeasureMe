package net.derekwilson.measureme.data.repository;

import java.util.ArrayList;
import java.util.List;

import com.google.inject.Inject;

import net.derekwilson.measureme.data.MeasureMeDatabaseHelper;
import net.derekwilson.measureme.data.schema.AlarmTable;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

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
		ContentValues values = alarmToContentValues(newItem);
		
		long insertId = database.insert(AlarmTable.TABLE_ALARM, null,values);

		logger.getCurrentApplicationLogger().debug("Alarms created with id {}.", insertId);
		return(getById(insertId));
	}

	public Alarm update(Alarm item) {
		ContentValues values = alarmToContentValues(item);
	 
		logger.getCurrentApplicationLogger().debug("Alarms updated with id {}.", item.getId());
	    database.update(AlarmTable.TABLE_ALARM, values, AlarmTable.COLUMN_ID + " = " + item.getId(), null);
		return(getById(item.getId()));
	}
	
	public void delete(Alarm item) {
		deleteById(item.getId());
	}

	public void deleteById(long id) {
		logger.getCurrentApplicationLogger().debug("Alarms deleted with id {}.", id);

		database.delete(AlarmTable.TABLE_ALARM, AlarmTable.COLUMN_ID + " = " + id, null);
	}

	public void deleteAll() {
		logger.getCurrentApplicationLogger().debug("Delete all alarms.");

		database.delete(AlarmTable.TABLE_ALARM, null, null);
	}

	public Alarm getById(long id) {
		Alarm alarm = null;
		Cursor cursor = database.query(AlarmTable.TABLE_ALARM, allColumns, AlarmTable.COLUMN_ID + " = " + id, null, null, null, null);
		try {
			cursor.moveToFirst();
			alarm = cursorToAlarm(cursor);
		}
		finally {
			if (cursor != null) {
				cursor.close();
			}
		}
		return alarm;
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

	private ContentValues alarmToContentValues(Alarm alarm) {
		ContentValues values = new ContentValues();
		values.put(AlarmTable.COLUMN_START, alarm.getStartTimeAsLong());
		values.put(AlarmTable.COLUMN_INTERVAL, alarm.getInterval());
		values.put(AlarmTable.COLUMN_ACTIVE, (alarm.getActive() ? 1 : 0));
		return values;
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

