package net.derekwilson.measureme.db.repository;

import com.google.inject.Inject;

import net.derekwilson.measureme.db.MeasureMeDatabaseHelper;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

public abstract class BaseRepository implements IBaseRepository {
	protected SQLiteDatabase database;
	@Inject
	protected MeasureMeDatabaseHelper dbHelper;

	public void open() throws SQLException {
		database = dbHelper.getWritableDatabase();
	}

	public void close() {
		dbHelper.close();
	}
}

