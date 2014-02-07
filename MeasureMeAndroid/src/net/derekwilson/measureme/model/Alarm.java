package net.derekwilson.measureme.model;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Formatter;

import net.derekwilson.measureme.utility.DateConverter;

public class Alarm {

	private long id;
	private Calendar starttime;
	private long interval;
	private boolean active;

	public Alarm() {
		this.starttime = Calendar.getInstance();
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

	public long getStartTimeAsLong() {
		return starttime.getTimeInMillis();
	}

	public void setStartTime(Calendar starttime) {
		this.starttime = starttime;
	}

	public void setStartTimeFromLong(long milliseconds) {
		this.starttime.setTimeInMillis(milliseconds);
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
		SimpleDateFormat format = new SimpleDateFormat("dd/MMM/yyyy 'at' HH:mm");
		return format.format(this.starttime.getTime());
	}	
}
