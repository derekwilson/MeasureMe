package net.derekwilson.measureme.data.repository;

import com.google.inject.Inject;

import net.derekwilson.measureme.data.MeasureMeDatabaseHelper;
import net.derekwilson.measureme.data.interfaces.IBaseRepository;
import net.derekwilson.measureme.data.interfaces.IRepositoryAction;
import net.derekwilson.measureme.logging.ILoggerFactory;
import net.derekwilson.measureme.model.Alarm;
import android.content.Context;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

public abstract class BaseRepository implements IBaseRepository {
	// there can be only one - if we want to share the open context across repos
	protected static SQLiteDatabase database;

	@Inject
	protected MeasureMeDatabaseHelper dbHelper;

	@Inject
    private ILoggerFactory logger;

	@Inject
	public BaseRepository(Context context) {
		dbHelper = new MeasureMeDatabaseHelper(context);
	}

	public void open() throws SQLException {
		database = dbHelper.getWritableDatabase();
		//database.setForeignKeyConstraintsEnabled(true); 
		if (!database.isReadOnly()) {
			// Enable foreign key constraints
			database.execSQL("PRAGMA foreign_keys=ON;");
		}
	}

	public void close() {
		dbHelper.close();
	}

	// lack of generic delegates means that this function must be declared here rather than in the base class
	public void executeInOpenContext(IRepositoryAction action) {
		synchronized (this) {
			try {
				logger.getCurrentApplicationLogger().debug("DB opened");
				open();
			    action.execute();
			}
			catch (Exception e) {
				logger.getCurrentApplicationLogger().error("DB Error ", e);
			}
			finally {
				close();
				logger.getCurrentApplicationLogger().debug("DB closed");
			}
		}
	}
}

