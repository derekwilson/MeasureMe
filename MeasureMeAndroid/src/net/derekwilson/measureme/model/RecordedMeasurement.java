package net.derekwilson.measureme.model;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class RecordedMeasurement {
	private Measurement measurement;
	private Calendar timeRecorded;
	private long measurementScaleValue;
	private String label;

	public Measurement getMeasurement() {
		return measurement;
	}

	public void setMeasurement(Measurement measurement) {
		this.measurement = measurement;
	}
	
	public long getMeasurementScaleValue() {
		return measurementScaleValue;
	}

	public void setMeasurementScaleValueId(long value) {
		this.measurementScaleValue = value;
	}
	
	public Calendar getRecordedTime() {
		return timeRecorded;
	}

	public void setRecordedTime(Calendar time) {
		this.timeRecorded = time;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getHeaders() {
		return "Time,Value,Label";
	}

	// Will be used to render the recorded measurement
	@Override
	public String toString() {
	    StringBuffer buffer = new StringBuffer();

		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm");
		buffer.append(format.format(this.timeRecorded.getTime()));
		buffer.append(",");
		buffer.append(this.measurementScaleValue);
		buffer.append(",");
		buffer.append(this.label);

		return buffer.toString();
	}	
}
