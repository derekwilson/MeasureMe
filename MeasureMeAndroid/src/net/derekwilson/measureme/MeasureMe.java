package net.derekwilson.measureme;

import net.derekwilson.measureme.ioc.IoCModule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dagger.ObjectGraph;

import android.app.Application;

public class MeasureMe extends Application {

	final Logger logger = LoggerFactory.getLogger(MeasureMe.class);
	private ObjectGraph objectGraph;
	
	@Override
    public void onCreate() {
		logger.debug("Application started");

		objectGraph = ObjectGraph.create(new IoCModule());

		logger.debug("Object graph bound");

		super.onCreate();
    }
	
	public ObjectGraph getObjectGraph() {
        return this.objectGraph;
    }
}
