package net.derekwilson.measureme.model;

import java.util.Calendar;

import net.derekwilson.measureme.utility.DateConverter;

public class Alarm {

	private long id;
	private Calendar starttime;
	private long interval;
	private boolean active;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Calendar getStartTime() {
		return starttime;
	}

	public long getStartTimeAsLong() {
		return DateConverter.formatDateAsLong(starttime);
	}

	public void setStartTime(Calendar starttime) {
		this.starttime = starttime;
	}

	public void setStartTimeFromLong(long starttime) {
		this.starttime = DateConverter.getCalendarFromFormattedLong(starttime);
	}
	
	public long getInterval() {
		return interval;
	}

	public void setInterval(long interval) {
		this.interval = interval;
	}

	public boolean getActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	// Will be used by the ArrayAdapter in the ListView
	@Override
	public String toString() {
		return DateConverter.getFormattedDate(starttime);
	}	
}
