package net.derekwilson.measureme.model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class Measurement {
	private long id;
	private String name;
	private boolean editable;
	private boolean recordMissed;
	private List<MeasurementScaleValue> scale;

	public Measurement() {
		scale = new ArrayList<MeasurementScaleValue>();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public boolean getEditable() {
		return editable;
	}

	public void setEditable(boolean editable) {
		this.editable = editable;
	}

	public boolean getRecordMissed() {
		return recordMissed;
	}

	public void setRecordMissed(boolean recordMissed) {
		this.recordMissed = recordMissed;
	}

	public List<MeasurementScaleValue> getScale() {
		return scale;
	}

	public void setScale(List<MeasurementScaleValue> scale) {
		this.scale = scale;
	}

	// Will be used by the ArrayAdapter in the ListView
	@Override
	public String toString() {
		return name;
	}	
}
