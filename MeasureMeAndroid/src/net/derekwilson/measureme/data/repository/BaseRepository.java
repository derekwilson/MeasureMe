package net.derekwilson.measureme.data.repository;

import com.google.inject.Inject;

import net.derekwilson.measureme.data.MeasureMeDatabaseHelper;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

public abstract class BaseRepository implements IBaseRepository {
	protected SQLiteDatabase database;

	@Inject
	protected MeasureMeDatabaseHelper dbHelper;

	@Inject
    private ILoggerFactory logger;


	public void open() throws SQLException {
		database = dbHelper.getWritableDatabase();
	}

	public void close() {
		dbHelper.close();
	}

	// lack of generic delegates means that this function must be declared here rather than in the base class
	public void executeInOpenContext(IRepositoryAction action) {
		try {
			logger.getCurrentApplicationLogger().debug("DB opened");
			open();
		    action.execute();
		}
		finally {
			close();
			logger.getCurrentApplicationLogger().debug("DB closed");
		}
	}
}

