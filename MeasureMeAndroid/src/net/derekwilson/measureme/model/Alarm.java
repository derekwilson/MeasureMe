package net.derekwilson.measureme.model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class Alarm {

	private long id;
	private Calendar starttime;
	private Interval interval;
	private boolean active;
	private List<Measurement> measurements;

	public Alarm(Calendar currentTime) {
		this.starttime = currentTime;
		measurements = new ArrayList<Measurement>();
		this.interval = new Interval(1,Interval.STRIDE_DAY);
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Calendar getStartTime() {
		return starttime;
	}

	public long getStartTimeInMillis() {
		return starttime.getTimeInMillis();
	}

	public void setStartTime(Calendar starttime) {
		this.starttime = starttime;
	}

	public void setStartTimeFromLong(long milliseconds) {
		this.starttime.setTimeInMillis(milliseconds);
	}
	
	public Interval getInterval() {
		return interval;
	}

	public void setInterval(Interval interval) {
		this.interval = interval;
	}

	public boolean getActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public List<Measurement> getMeasurements() {
		return measurements;
	}

	public void setMeasurements(List<Measurement> measurements) {
		this.measurements = measurements;
	}

	public long getIntervalMilliseconds() {
		return this.interval.getMilliseconds();
	}

	public long getNextTriggerMilliseconds(Calendar currentTime) {
		long returnValue = getStartTimeInMillis();
		// in the past
		if (returnValue < currentTime.getTimeInMillis()) {
			// find the next time after the current time
			while (returnValue < currentTime.getTimeInMillis()) {
				returnValue += getIntervalMilliseconds();
			}
		}
		return returnValue;
	}
	
	// Will be used by the ArrayAdapter in the ListView
	@Override
	public String toString() {
		SimpleDateFormat format = new SimpleDateFormat("dd/MMM/yyyy 'at' HH:mm");
		return format.format(this.starttime.getTime());
	}	
}
