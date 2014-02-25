package net.derekwilson.measureme.model;

import java.sql.Date;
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
	private long daymask;
	private long hourmask;

	public Alarm(Calendar currentTime) {
		this.starttime = currentTime;
		measurements = new ArrayList<Measurement>();
		this.interval = new Interval(1,Interval.STRIDE_DAY);

		this.daymask = 0x07F;			// allow every day
		this.hourmask = 0x0FFFFFF;		// allow every hour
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

	public String getNextTriggerTimeFormatted(Calendar currentTime) {
		long trigger = getNextTriggerMilliseconds(currentTime);
    	Date triggerTime = new Date(trigger);
		SimpleDateFormat format = new SimpleDateFormat("EEE dd MMM 'at' HH:mm");
		return format.format(triggerTime);
	}

	public long getDayMask() {
		return daymask;
	}

	public void setDayMask(long daymask) {
		this.daymask = daymask;
	}

	public String getDayMaskAsValueString(String[] value) {
		long mask = 0x01;
		boolean first = true;
		StringBuilder retValue = new StringBuilder();
		for (int position=0; position<value.length; position++) {
			if ((mask & daymask) != 0x00) {
				if (first) {
					first = false;
				}
				else {
					retValue.append(",");
				}
				retValue.append(value[position]);
			}
			mask = mask << 1;
		}
		return retValue.toString();
	}
	
	public long getHourMask() {
		return hourmask;
	}

	public void setHourMask(long hourmask) {
		this.hourmask = hourmask;
	}

	// Will be used by the ArrayAdapter in the ListView
	@Override
	public String toString() {
		SimpleDateFormat format = new SimpleDateFormat("dd/MMM/yyyy 'at' HH:mm");
		return format.format(this.starttime.getTime());
	}	
}
